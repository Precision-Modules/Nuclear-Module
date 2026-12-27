package com.precision.nuclear.common.metatileentities.multiblocks;

import com.precision.nuclear.api.capability.impl.ReactorLogic;
import com.precision.nuclear.api.gui.NuclearGuiTextures;
import com.precision.nuclear.api.textures.NuclearTextures;
import com.precision.nuclear.common.blocks.BlockNuclearCasing;
import com.precision.nuclear.common.blocks.NuclearBlocks;
import com.precision.nuclear.common.fluids.NuclearFluids;
import com.precision.nuclear.common.items.FuelRod;
import com.precision.nuclear.common.metatileentities.NuclearMetaTileEntities;
import com.precision.nuclear.common.metatileentities.multiblockparts.FuelHatch;

import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.*;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.*;
import gregtech.api.pattern.*;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.BlockBoilerCasing;
import gregtech.common.blocks.MetaBlocks;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.*;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

public final class NuclearReactor extends PlantController {
    private final List<FuelHatch> hatches = new ArrayList<>();
    private final int tier;
    private final ReactorLogic logic;
    private boolean enabled;
    private int flow;
    private int loadedRods;

    public NuclearReactor(ResourceLocation id, int tier) {
        super(id);
        this.tier = tier;
        logic = new ReactorLogic(tier);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity holder) {
        return new NuclearReactor(metaTileEntityId, tier);
    }

    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart part) {
        return NuclearTextures.REACTOR_CASING;
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        for (IMultiblockPart part : getMultiblockParts())
            if (part instanceof FuelHatch) hatches.add((FuelHatch) part);
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        hatches.clear();
        enabled = false;
        flow = 0;
    }

    private void stop(String cause) {
        logic.stop(cause);
        enabled = false;
        markDirty();
    }

    @Override
    protected boolean processTick() {
        runMachine();
        return enabled && logic.loaded();
    }

    private void runMachine() {
        flow = 0;
        int load = 0;
        loadedRods = 0;
        for (FuelHatch hatch : hatches) {
            FuelRod rod = hatch.rod();
            if (rod == null) continue;
            loadedRods++;
            int power = logic.contribution(rod.type.tier, rod.cells, hatch.getLevel());
            if (power < 0) {
                if (enabled) stop("fuel");
                load = 0;
                break;
            }
            load += power;
        }
        logic.setLoad(load);
        if (!enabled || !logic.trip().isEmpty() || !logic.loaded()) {
            if (logic.heat() > 0) {
                logic.cool();
                markDirty();
            }
            return;
        }
        int amount = logic.flow();
        FluidStack cold =
                new FluidStack(
                        logic.fast() ? NuclearFluids.SUPER : NuclearFluids.COOLANT,
                        Math.max(1, amount));
        FluidStack hot =
                new FluidStack(
                        logic.fast() ? NuclearFluids.HOT_SUPER : NuclearFluids.HOT, cold.amount);
        if (!available(cold)) {
            stop("coolant");
            return;
        }
        if (outputs.fill(hot, false) != hot.amount) {
            stop("blocked");
            return;
        }
        if (amount > 0) {
            inputs.drain(cold, true);
            outputs.fill(hot, true);
            flow = amount;
        }
        logic.advance();
        for (FuelHatch hatch : hatches) hatch.burn(logic.wear(hatch.getLevel()));
        markDirty();
    }

    @Override
    protected ICubeRenderer getFrontOverlay() {
        return Textures.FUSION_REACTOR_OVERLAY;
    }

    private void display(List<ITextComponent> lines) {
        if (!isStructureFormed()) {
            lines.add(new TextComponentTranslation("nuclear.unformed"));
            return;
        }
        lines.add(statusLine(logic.trip(), operatingState()));
        lines.add(new TextComponentTranslation(logic.fast() ? "nuclear.fast" : "nuclear.normal"));
        lines.add(new TextComponentTranslation("nuclear.rods", loadedRods, hatches.size()));
        lines.add(
                new TextComponentTranslation(
                        "nuclear.heat", logic.heat() * 100 / ReactorLogic.WARMUP));
        lines.add(new TextComponentTranslation("nuclear.load", (int) (logic.fraction() * 100)));
        lines.add(new TextComponentTranslation("nuclear.flow", flow));
        lines.add(
                new TextComponentTranslation(
                        "nuclear.nominal", ReactorLogic.POWER[tier] * (logic.fast() ? 2 : 1)));
    }

    private String operatingState() {
        if (!enabled) return "off";
        if (!logic.loaded()) return "no_load";
        return logic.heat() < ReactorLogic.WARMUP ? "warming" : "running";
    }

    private void setEnabled(boolean value) {
        enabled = value && logic.trip().isEmpty() && isStructureFormed();
        markDirty();
    }

    private void toggleMode() {
        if (enabled) return;
        logic.setFast(!logic.fast());
        markDirty();
    }

    private void resetTrip() {
        logic.reset();
        markDirty();
    }

    private void moveRods(int delta) {
        for (FuelHatch hatch : hatches) hatch.adjust(delta);
    }

    @Override
    protected ModularUI createUI(EntityPlayer player) {
        return ModularUI.builder(NuclearGuiTextures.NUCLEAR_REACTOR_BACKGROUND, 176, 164)
                .label(11, 9, getMetaFullName(), 0xffffff)
                .widget(new AdvancedTextWidget(11, 23, this::display, 0xffffff).setMaxWidthLimit(137))
                .widget(new ToggleButtonWidget(155, 3, 16, 16, NuclearGuiTextures.TURN_BUTTON,
                        () -> enabled, this::setEnabled))
                .widget(new ClickButtonWidget(155, 35, 16, 16, "", c -> moveRods(c.isShiftClick ? -10 : -1))
                        .setButtonTexture(NuclearGuiTextures.REACTOR_ROD_UP_BUTTON)
                        .setTooltipText("nuclear.up.all"))
                .widget(new ClickButtonWidget(155, 53, 16, 16, "", c -> moveRods(c.isShiftClick ? 10 : 1))
                        .setButtonTexture(NuclearGuiTextures.REACTOR_ROD_DOWN_BUTTON)
                        .setTooltipText("nuclear.down.all"))
                .widget(new ClickButtonWidget(10, 130, 60, 18, "nuclear.mode", c -> toggleMode())
                        .setTooltipText("nuclear.mode.hint"))
                .widget(new ClickButtonWidget(75, 130, 60, 18, "nuclear.reset", c -> resetTrip())
                        .setTooltipText("nuclear.reset.hint"))
                .widget(new ProgressWidget(() -> (double) logic.heat() / ReactorLogic.WARMUP, 158, 111, 10, 36)
                        .setProgressBar(null, NuclearGuiTextures.REACTOR_HEAT_BAR, ProgressWidget.MoveType.VERTICAL))
                .build(getHolder(), player);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("Enabled", enabled);
        tag.setBoolean("Fast", logic.fast());
        tag.setInteger("Heat", logic.heat());
        tag.setLong("Remainder", logic.remainder());
        tag.setString("Trip", logic.trip());
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        logic.restore(
                tag.getInteger("Heat"),
                tag.getLong("Remainder"),
                tag.getBoolean("Fast"),
                tag.getString("Trip"));
        enabled = tag.getBoolean("Enabled") && logic.trip().isEmpty();
    }

    @Override
    protected BlockPattern createStructurePattern() {
        FactoryBlockPattern pattern = FactoryBlockPattern.start();
        if (tier == 0)
            pattern.aisle("#CCC#", "#CCC#", "##C##", "#####")
                    .aisle("CCCCC", "CR#RC", "#RCR#", "#CCC#")
                    .aisle("CCCCC", "C###C", "CC#CC", "#CFC#")
                    .aisle("CCCCC", "CR#RC", "#RCR#", "#CCC#")
                    .aisle("#CCC#", "#CSC#", "##C##", "#####");
        if (tier == 1)
            pattern.aisle("#CCCCC#", "#CCCCC#", "##CCC##", "##CCC##", "###C###", "#######")
                    .aisle("CCCCCCC", "CR###RC", "#R###R#", "#R###R#", "#RCCCR#", "##CCC##")
                    .aisle("CCCCCCC", "C#####C", "C#####C", "C#####C", "#C###C#", "#CFFFC#")
                    .aisle("CCCCCCC", "C#####C", "C#####C", "C#####C", "CC###CC", "#CFFFC#")
                    .aisle("CCCCCCC", "C#####C", "C#####C", "C#####C", "#C###C#", "#CFFFC#")
                    .aisle("CCCCCCC", "CR###RC", "#R###R#", "#R###R#", "#RCCCR#", "##CCC##")
                    .aisle("#CCCCC#", "#CCSCC#", "##CCC##", "##CCC##", "###C###", "#######");
        if (tier == 2)
            pattern.aisle("##CCCCC##", "##CCCCC##", "###CCC###", "###CCC###", "####C####", "#########")
                    .aisle("#CCCCCCC#", "#C#####C#", "##R###R##", "##R###R##", "##RC#CR##", "##CCCCC##")
                    .aisle("CCCCCCCCC", "C#######C", "#R#####R#", "#R#####R#", "#R#####R#", "#CFFFFFC#")
                    .aisle("CCCCCCCCC", "C#######C", "C#######C", "C#######C", "#C#####C#", "#CFFFFFC#")
                    .aisle("CCCCCCCCC", "C#######C", "C#######C", "C#######C", "C#######C", "#CFFFFFC#")
                    .aisle("CCCCCCCCC", "C#######C", "C#######C", "C#######C", "#C#####C#", "#CFFFFFC#")
                    .aisle("CCCCCCCCC", "C#######C", "#R#####R#", "#R#####R#", "#R#####R#", "#CFFFFFC#")
                    .aisle("#CCCCCCC#", "#C#####C#", "##R###R##", "##R###R##", "##RC#CR##", "##CCCCC##")
                    .aisle("##CCCCC##", "##CCSCC##", "###CCC###", "###CCC###", "####C####", "#########");
        return pattern.where('S', selfPredicate())
                .where(
                        'C',
                        states(NuclearBlocks.CASING.getState(BlockNuclearCasing.Casings.REACTOR))
                                .or(autoAbilities(true, false))
                                .or(
                                        abilities(MultiblockAbility.EXPORT_FLUIDS)
                                                .setMinGlobalLimited(1)
                                                .setMaxGlobalLimited(2 + tier * 2))
                                .or(
                                        abilities(MultiblockAbility.IMPORT_FLUIDS)
                                                .setMinGlobalLimited(1)
                                                .setMaxGlobalLimited(1 + tier)))
                .where(
                        'R',
                        states(
                                MetaBlocks.BOILER_CASING.getState(
                                        BlockBoilerCasing.BoilerCasingType.STEEL_PIPE)))
                .where('F', metaTileEntities(NuclearMetaTileEntities.FUEL_HATCH))
                .where('#', any())
                .build();
    }
}
