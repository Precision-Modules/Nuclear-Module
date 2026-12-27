package com.precision.nuclear.common.metatileentities.multiblocks;

import static com.precision.nuclear.common.metatileentities.NuclearMetaTileEntities.*;

import static gregtech.api.metatileentity.multiblock.MultiblockAbility.*;

import com.precision.nuclear.api.capability.impl.ReactorLogic;
import com.precision.nuclear.common.fluids.NuclearFluids;
import com.precision.nuclear.common.items.FuelRod;
import com.precision.nuclear.common.items.NuclearItems;
import com.precision.nuclear.common.metatileentities.multiblockparts.FuelHatch;

import gregtech.api.capability.IEnergyContainer;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.recipes.Recipe;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.material.Materials;
import gregtech.api.util.BlockInfo;
import gregtech.common.metatileentities.MetaTileEntities;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Collections;
import java.util.UUID;

@Mod(
        modid = "nuclear_smoke",
        name = "Nuclear integration checks",
        version = "1",
        clientSideOnly = true,
        dependencies = "required-after:nuclear-module")
public final class PlantSmoke {
    private final String worldName = "NuclearSmoke-" + UUID.randomUUID();
    private boolean launched;
    private volatile boolean done;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void start(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (System.getProperty("nuclear.smoke.result") == null) return;
        if (done) {
            mc.shutdown();
        } else if (!launched && mc.currentScreen instanceof GuiMainMenu && mc.world == null) {
            launched = true;
            mc.launchIntegratedServer(
                    worldName,
                    worldName,
                    new WorldSettings(1L, GameType.CREATIVE, false, false, WorldType.FLAT));
        }
    }

    @Mod.EventHandler
    public void verify(FMLServerStartedEvent event) {
        if (!launched) return;
        WorldServer world =
                net.minecraftforge.fml.common.FMLCommonHandler.instance()
                        .getMinecraftServerInstance()
                        .getWorld(0);
        if (!worldName.equals(world.getWorldInfo().getWorldName())) return;
        try {
            require(JeiSmoke.verified, "JEI recipes or layouts missing");
            checkPlant(world);
            java.nio.file.Files.createFile(
                    java.nio.file.Paths.get(System.getProperty("nuclear.smoke.result")));
            System.out.println("NUCLEAR SMOKE PASSED");
        } catch (Throwable t) {
            System.err.println("NUCLEAR SMOKE FAILED");
            t.printStackTrace();
        } finally {
            done = true;
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static PlantController form(WorldServer world, PlantController sample, int index) {
        BlockInfo[][][] shape = sample.getMatchingShapes().get(0).getBlocks();
        PlantController controller = null;
        for (int x = 0; x < shape.length; x++) {
            for (int y = 0; y < shape[x].length; y++) {
                for (int z = 0; z < shape[x][y].length; z++) {
                    BlockInfo info = shape[x][y][z];
                    BlockPos pos = new BlockPos(index * 12 + x, 90 + y, z);
                    world.setBlockState(pos, info.getBlockState(), 2);
                    if (!(info.getTileEntity() instanceof IGregTechTileEntity)) continue;
                    MetaTileEntity proto =
                            ((IGregTechTileEntity) info.getTileEntity()).getMetaTileEntity();
                    if (proto instanceof IMultiblockAbilityPart) {
                        Object ability = ((IMultiblockAbilityPart<?>) proto).getAbility();
                        // VoidStudio's multi-ability fluid hatches return null from getAbility().
                        if (proto.getImportFluids().getTanks() > 0) proto = PROCESS_INPUT;
                        else if (proto.getExportFluids().getTanks() > 0) proto = PROCESS_OUTPUT;
                        if (ability == OUTPUT_ENERGY)
                            proto = MetaTileEntities.ENERGY_OUTPUT_HATCH[7];
                    }
                    IGregTechTileEntity holder = (IGregTechTileEntity) world.getTileEntity(pos);
                    holder.setMetaTileEntity(proto);
                    MetaTileEntity machine = holder.getMetaTileEntity();
                    machine.onPlacement();
                    machine.setFrontFacing(proto.getFrontFacing());
                    if (machine instanceof PlantController) controller = (PlantController) machine;
                }
            }
        }
        require(controller != null, "Missing controller");
        controller.checkStructurePattern();
        require(controller.isStructureFormed(), "Cannot form " + sample.metaTileEntityId);
        for (IFluidTank tank : controller.getAbilities(IMPORT_FLUIDS))
            require(
                    tank.getCapacity() == 2_000_000_000,
                    "Unexpected input hatch " + tank.getCapacity());
        for (IFluidTank tank : controller.getAbilities(EXPORT_FLUIDS))
            require(
                    tank.getCapacity() == 2_000_000_000,
                    "Unexpected output hatch " + tank.getCapacity());
        System.out.println("NUCLEAR formed " + sample.metaTileEntityId);
        return controller;
    }

    private static void checkPlant(WorldServer world) {
        MetaTileEntity[] machines = {
            FUEL_HATCH,
            PROCESS_INPUT,
            PROCESS_OUTPUT,
            REACTOR_EV,
            REACTOR_LUV,
            REACTOR_ZPM,
            HEAT_EXCHANGER,
            ADVANCED_HEAT_EXCHANGER,
            SUPERHEATED_TURBINE,
            PLASMA_TURBINE
        };
        for (MetaTileEntity machine : machines) {
            ItemStack expected = machine.getStackForm();
            require(
                    RecipeMaps.ASSEMBLER_RECIPES.getRecipeList().stream()
                            .anyMatch(
                                    recipe ->
                                            recipe.getOutputs().stream()
                                                    .anyMatch(expected::isItemEqual)),
                    "Missing controller or hatch recipe " + machine.metaTileEntityId);
        }
        for (FuelRod rod : NuclearItems.RODS) {
            Recipe recycling =
                    RecipeMaps.CENTRIFUGE_RECIPES.findRecipe(
                            2048,
                            Collections.singletonList(new ItemStack(rod.spent)),
                            Collections.emptyList());
            require(
                    recycling != null && recycling.getOutputs().get(0).getCount() == rod.cells,
                    "Invalid recovery for " + rod.getRegistryName());
            require(
                    RecipeMaps.ASSEMBLER_RECIPES.getRecipeList().stream()
                            .anyMatch(
                                    r ->
                                            r.getOutputs().stream()
                                                    .anyMatch(stack -> stack.getItem() == rod)),
                    "Missing assembler recipe " + rod.getRegistryName());
        }
        NuclearReactor[] reactors = {REACTOR_EV, REACTOR_LUV, REACTOR_ZPM};
        for (int i = 0; i < reactors.length; i++) {
            PlantController reactor = form(world, reactors[i], i);
            int slots = 0;
            for (IMultiblockPart part : reactor.getMultiblockParts()) {
                if (!(part instanceof FuelHatch)) continue;
                FuelHatch hatch = (FuelHatch) part;
                ItemStack invalid = new ItemStack(NuclearItems.RODS.get(0).spent);
                require(
                        !hatch.getImportItems().insertItem(0, invalid, true).isEmpty(),
                        "Spent rod accepted");
                hatch.adjust(10);
                hatch.getImportItems()
                        .insertItem(0, new ItemStack(NuclearItems.RODS.get(3 * i + 2)), false);
                slots++;
            }
            require(slots == ReactorLogic.SLOTS[i], "Incorrect fuel hatch count");
            NBTTagCompound tag = reactor.writeToNBT(new NBTTagCompound());
            tag.setBoolean("Enabled", true);
            tag.setInteger("Heat", ReactorLogic.WARMUP);
            reactor.readFromNBT(tag);
            fill(reactor, new FluidStack(NuclearFluids.COOLANT, 100000));
            for (int tick = 0; tick < 5; tick++) reactor.updateFormedValid();
            FluidStack hot = reactor.outputs.drain(100000, true);
            require(
                    hot != null && hot.amount * 80 == 5 * ReactorLogic.POWER[i],
                    "Reactor flow " + i);
            reactor.inputs.drain(100000, true);
            tag.setBoolean("Fast", true);
            reactor.readFromNBT(tag);
            fill(reactor, new FluidStack(NuclearFluids.SUPER, 100000));
            for (int tick = 0; tick < 5; tick++) reactor.updateFormedValid();
            take(reactor, new FluidStack(NuclearFluids.HOT_SUPER, hot.amount));
            reactor.inputs.drain(100000, true);
            reactor.updateFormedValid();
            NBTTagCompound stopped = reactor.writeToNBT(new NBTTagCompound());
            require(
                    "coolant".equals(stopped.getString("Trip")) && !stopped.getBoolean("Enabled"),
                    "Coolant trip");
            reactor.readFromNBT(stopped);
            reactor.inputs.fill(new FluidStack(NuclearFluids.COOLANT, 1000), true);
            reactor.updateFormedValid();
            require(
                    !reactor.isActive() && reactor.outputs.drain(1, false) == null,
                    "Trip lost after restore");
            for (IMultiblockPart part : reactor.getMultiblockParts()) {
                if (!(part instanceof FuelHatch)) continue;
                FuelHatch hatch = (FuelHatch) part;
                NBTTagCompound saved = hatch.writeToNBT(new NBTTagCompound());
                hatch.getImportItems().extractItem(0, 1, false);
                hatch.adjust(-10);
                hatch.readFromNBT(saved);
                require(
                        hatch.getLevel() == 10
                                && FuelRod.wear(hatch.getImportItems().getStackInSlot(0)) == 150,
                        "Fuel state lost after restore");
                hatch.burn(ReactorLogic.LIFE - 150);
                require(
                        hatch.getImportItems().extractItem(0, 1, false).getItem()
                                == NuclearItems.RODS.get(3 * i + 2).spent,
                        "Wrong spent rod");
            }
        }
        HeatExchanger basic = (HeatExchanger) form(world, HEAT_EXCHANGER, 3);
        PlantController advanced = form(world, ADVANCED_HEAT_EXCHANGER, 4);
        PlantController steam = form(world, SUPERHEATED_TURBINE, 5);
        PlantController plasma = form(world, PLASMA_TURBINE, 6);

        fill(basic, new FluidStack(NuclearFluids.HOT, 10));
        fill(basic, Materials.Water.getFluid(10));
        basic.updateFormedValid();
        take(basic, Materials.Steam.getFluid(1600));
        take(basic, new FluidStack(NuclearFluids.COOLANT, 10));

        fill(basic, new FluidStack(NuclearFluids.HOT_SUPER, 129));
        fill(basic, Materials.DistilledWater.getFluid(129));
        basic.updateFormedValid();
        take(basic, new FluidStack(NuclearFluids.SUPER, 129));
        fill(steam, take(basic, new FluidStack(NuclearFluids.STEAM, 160)));
        generate(steam, 160);
        fill(advanced, take(basic, new FluidStack(NuclearFluids.STEAM, 20480)));
        fill(advanced, Materials.Helium.getPlasma(1));
        advanced.updateFormedValid();
        take(advanced, Materials.Helium.getFluid(1));
        fill(plasma, take(advanced, new FluidStack(NuclearFluids.PLASMA, 20480)));
        generate(plasma, 102400);

        fill(basic, new FluidStack(NuclearFluids.HOT, 1));
        basic.updateFormedValid();
        require(
                "water".equals(basic.writeToNBT(new NBTTagCompound()).getString("Trip")),
                "Water trip");
        fill(basic, Materials.Water.getFluid(1));
        basic.updateFormedValid();
        require(basic.available(Materials.Water.getFluid(1)), "Water trip did not latch");
        basic.resetTrip();
        basic.outputs.fill(Materials.Helium.getFluid(1), true);
        basic.updateFormedValid();
        require(
                "blocked".equals(basic.writeToNBT(new NBTTagCompound()).getString("Trip")),
                "One free output tank");
        require(
                basic.available(Materials.Water.getFluid(1))
                        && basic.available(new FluidStack(NuclearFluids.HOT, 1)),
                "Inputs lost on blocked output");
        take(basic, Materials.Helium.getFluid(1));
        basic.resetTrip();
        basic.updateFormedValid();
        take(basic, Materials.Steam.getFluid(160));
    }

    private static void fill(PlantController controller, FluidStack fluid) {
        require(
                controller.inputs.fill(fluid, true) == fluid.amount,
                "Input " + fluid.getFluid().getName());
    }

    private static FluidStack take(PlantController controller, FluidStack fluid) {
        FluidStack actual = controller.outputs.drain(fluid, true);
        require(
                actual != null && actual.amount == fluid.amount,
                "Output " + fluid.getFluid().getName());
        return actual;
    }

    private static void generate(PlantController turbine, int expected) {
        IEnergyContainer dynamo = turbine.getAbilities(OUTPUT_ENERGY).get(0);
        long initial = dynamo.getEnergyStored();
        turbine.updateFormedValid();
        require(
                dynamo.getEnergyStored() - initial == expected,
                "Dynamo output " + turbine.metaTileEntityId);
        take(turbine, Materials.DistilledWater.getFluid(expected == 160 ? 1 : 128));
    }
}
