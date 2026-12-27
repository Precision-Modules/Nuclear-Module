package com.precision.nuclear;

import gregtech.api.capability.IEnergyContainer;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.AdvancedTextWidget;
import gregtech.api.gui.widgets.ClickButtonWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.*;
import gregtech.api.pattern.*;
import gregtech.api.unification.material.Materials;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.common.blocks.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fluids.*;
import java.util.List;
import static com.precision.nuclear.SteamBalance.*;

final class SteamPlant extends PlantController {
    enum Kind { HEAT_EXCHANGER, ADVANCED_HEAT_EXCHANGER, SUPERHEATED_TURBINE, PLASMA_TURBINE }
    private final Kind kind;
    private final boolean turbine;
    private String trip = "";
    private int rate;

    SteamPlant(ResourceLocation id, Kind kind) {
        super(id);
        this.kind = kind;
        turbine = kind == Kind.SUPERHEATED_TURBINE || kind == Kind.PLASMA_TURBINE;
    }

    @Override public MetaTileEntity createMetaTileEntity(IGregTechTileEntity holder) {
        return new SteamPlant(metaTileEntityId, kind);
    }

    @Override public ICubeRenderer getBaseTexture(IMultiblockPart part) {
        return turbine ? NuclearModule.turbineTexture : NuclearModule.reactorTexture;
    }

    private int units(FluidStack unit, int limit) {
        if (limit <= 0) return 0;
        FluidStack request = unit.copy();
        request.amount *= limit;
        FluidStack found = inputs.drain(request, false);
        return found == null ? 0 : found.amount / unit.amount;
    }

    private void stop(String cause) {
        trip = cause;
        markDirty();
    }

    void resetTrip() {
        trip = "";
        markDirty();
    }

    @Override protected boolean hasRotor() { return turbine; }

    @Override protected boolean processTick() {
        runMachine();
        return rate > 0;
    }

    private void runMachine() {
        rate = 0;
        if (!trip.isEmpty()) return;
        if (turbine) generate();
        else if (kind == Kind.ADVANCED_HEAT_EXCHANGER) {
            exchange(new FluidStack(PlantFluids.STEAM, HELIUM_BATCH), Materials.Helium.getPlasma(1),
                    new FluidStack(PlantFluids.PLASMA, HELIUM_BATCH), Materials.Helium.getFluid(1), 64);
        } else {
            boolean fast = available(new FluidStack(PlantFluids.HOT_SUPER, 1));
            FluidStack water = Materials.DistilledWater.getFluid(1);
            if (!available(water)) water = Materials.Water.getFluid(1);
            exchange(new FluidStack(fast ? PlantFluids.HOT_SUPER : PlantFluids.HOT, 1), water,
                    fast ? new FluidStack(PlantFluids.STEAM, EXPANSION) : Materials.Steam.getFluid(EXPANSION),
                    new FluidStack(fast ? PlantFluids.SUPER : PlantFluids.COOLANT, 1), 8192);
        }
    }

    private void exchange(FluidStack hot, FluidStack feed, FluidStack steam, FluidStack returned, int limit) {
        int count = units(hot, limit);
        if (count == 0) return;
        count = Math.min(count, units(feed, count));
        if (count == 0) {
            if (kind == Kind.HEAT_EXCHANGER) stop("water");
            return;
        }
        // Reserve distinct tanks so two simulated fills cannot claim the same empty hatch.
        List<IFluidTank> tanks = getAbilities(MultiblockAbility.EXPORT_FLUIDS);
        IFluidTank first = null, second = null;
        int best = 0;
        steam.amount *= count;
        returned.amount *= count;
        for (IFluidTank a : tanks) {
            int capacity = a.fill(steam, false) / (steam.amount / count);
            if (capacity <= best) continue;
            for (IFluidTank b : tanks) {
                if (a == b) continue;
                int fits = Math.min(capacity, b.fill(returned, false) / (returned.amount / count));
                if (fits > best) {
                    first = a;
                    second = b;
                    best = fits;
                }
            }
        }
        if (best == 0) { stop("blocked"); return; }
        hot.amount *= best;
        feed.amount *= best;
        steam.amount = steam.amount / count * best;
        returned.amount = returned.amount / count * best;
        inputs.drain(hot, true);
        inputs.drain(feed, true);
        first.fill(steam, true);
        second.fill(returned, true);
        rate = steam.amount;
    }

    private void generate() {
        boolean plasma = kind == Kind.PLASMA_TURBINE;
        FluidStack steam = new FluidStack(plasma ? PlantFluids.PLASMA : PlantFluids.STEAM, EXPANSION);
        int eu = EXPANSION * (plasma ? PLASMA_EU : SUPER_EU);
        IEnergyContainer dynamo = getAbilities(MultiblockAbility.OUTPUT_ENERGY).get(0);
        long power = Math.min(dynamo.getEnergyCanBeInserted(), dynamo.getOutputVoltage() * dynamo.getOutputAmperage());
        int count = units(steam, (int) Math.min(8192, power / eu));
        if (count == 0) return;
        FluidStack water = Materials.DistilledWater.getFluid(count);
        if (outputs.fill(water, false) != count) { stop("blocked"); return; }
        steam.amount *= count;
        inputs.drain(steam, true);
        outputs.fill(water, true);
        rate = (int) dynamo.addEnergy((long) count * eu);
    }

    @Override protected ModularUI createUI(EntityPlayer player) {
        return ModularUI.defaultBuilder().label(7, 6, getMetaFullName())
                .widget(new AdvancedTextWidget(8, 22, lines -> {
                    if (!isStructureFormed()) lines.add(new TextComponentTranslation("nuclear.unformed"));
                    else if (!trip.isEmpty()) lines.add(new TextComponentTranslation("nuclear.trip." + trip));
                    else lines.add(new TextComponentTranslation(turbine ? "nuclear.power" : "nuclear.steam", rate));
                }, 0x404040))
                .widget(new ClickButtonWidget(8, 52, 65, 18, "nuclear.reset", c -> resetTrip()))
                .bindPlayerInventory(player.inventory).build(getHolder(), player);
    }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("Trip", trip);
        return tag;
    }

    @Override public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        trip = tag.getString("Trip");
    }

    @Override protected BlockPattern createStructurePattern() {
        FactoryBlockPattern pattern = FactoryBlockPattern.start();
        if (turbine) {
            pattern.aisle("CCC", "CEC", "CCC")
                    .aisle("CCC", "CGC", "CCC").setRepeatable(kind == Kind.PLASMA_TURBINE ? 5 : 3)
                    .aisle("CCC", "CSC", "CCC")
                    .where('E', abilities(MultiblockAbility.OUTPUT_ENERGY))
                    .where('G', states(MetaBlocks.TURBINE_CASING.getState(BlockTurbineCasing.TurbineCasingType.STEEL_GEARBOX)));
        } else {
            pattern.aisle("CCC", "CCC", "CCC")
                    .aisle("CCC", "CPC", "CCC").setRepeatable(kind == Kind.HEAT_EXCHANGER ? 2 : 4)
                    .aisle("CCC", "CSC", "CCC")
                    .where('P', states(MetaBlocks.BOILER_CASING.getState(BlockBoilerCasing.BoilerCasingType.STEEL_PIPE)));
        }
        BlockCasing.Casings casing = turbine ? BlockCasing.Casings.ADVANCED_TURBINE : BlockCasing.Casings.REACTOR;
        return pattern.where('S', selfPredicate())
                .where('C', states(NuclearModule.casing.getState(casing)).setMinGlobalLimited(16)
                        .or(autoAbilities(true, false))
                        .or(abilities(MultiblockAbility.IMPORT_FLUIDS).setMinGlobalLimited(turbine ? 1 : 2))
                        .or(abilities(MultiblockAbility.EXPORT_FLUIDS).setMinGlobalLimited(turbine ? 1 : 2)))
                .build();
    }
}
