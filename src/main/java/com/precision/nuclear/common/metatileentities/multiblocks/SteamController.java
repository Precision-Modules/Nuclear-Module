package com.precision.nuclear.common.metatileentities.multiblocks;


import com.precision.nuclear.common.blocks.BlockNuclearCasing.Casings;
import com.precision.nuclear.common.blocks.NuclearBlocks;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.AdvancedTextWidget;
import gregtech.api.gui.widgets.ClickButtonWidget;
import gregtech.api.metatileentity.multiblock.*;
import gregtech.api.pattern.*;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fluids.*;

import java.util.List;

abstract class SteamController extends PlantController {
    private String trip = "";
    protected int rate;
    protected int throughput;
    protected String status;

    SteamController(ResourceLocation id) {
        super(id);
    }

    protected int units(FluidStack unit, int limit) {
        if (limit <= 0) return 0;
        FluidStack request = unit.copy();
        request.amount *= limit;
        FluidStack found = inputs.drain(request, false);
        return found == null ? 0 : found.amount / unit.amount;
    }

    protected void stop(String cause) {
        trip = cause;
        markDirty();
    }

    void resetTrip() {
        trip = "";
        markDirty();
    }

    protected abstract void runMachine();

    protected abstract void addRates(List<ITextComponent> lines);

    @Override
    protected final boolean processTick() {
        rate = 0;
        throughput = 0;
        status = "waiting";
        if (trip.isEmpty()) runMachine();
        return rate > 0;
    }

    private void display(List<ITextComponent> lines) {
        if (!isStructureFormed()) {
            lines.add(new TextComponentTranslation("nuclear.unformed"));
            return;
        }
        lines.add(statusLine(trip, rate > 0 ? "running" : status));
        addRates(lines);
    }

    @Override
    protected ModularUI createUI(EntityPlayer player) {
        return ModularUI.defaultBuilder()
                .label(7, 5, getMetaFullName())
                .image(7, 16, 162, 44, GuiTextures.DISPLAY)
                .widget(
                        new AdvancedTextWidget(12, 21, this::display, 0xffffff)
                                .setMaxWidthLimit(152))
                .widget(
                        new ClickButtonWidget(7, 62, 162, 16, "nuclear.reset", c -> resetTrip())
                                .setTooltipText("nuclear.reset.hint"))
                .bindPlayerInventory(player.inventory)
                .build(getHolder(), player);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("Trip", trip);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        trip = tag.getString("Trip");
    }

    protected TraceabilityPredicate shell(Casings casing, int minimum, int ports) {
        return states(NuclearBlocks.CASING.getState(casing))
                .setMinGlobalLimited(minimum)
                .or(autoAbilities(true, false))
                .or(abilities(MultiblockAbility.IMPORT_FLUIDS).setMinGlobalLimited(ports))
                .or(abilities(MultiblockAbility.EXPORT_FLUIDS).setMinGlobalLimited(ports));
    }
}
