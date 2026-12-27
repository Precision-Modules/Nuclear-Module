package com.precision.nuclear.common.metatileentities.multiblocks;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;

import gregtech.api.capability.impl.FluidTankList;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockWithDisplayBase;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.client.renderer.texture.Textures;

import java.util.List;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public abstract class PlantController extends MultiblockWithDisplayBase {
    private static final int RUNNING = 502;
    private boolean running;

    @Override
    public boolean isActive() {
        return isStructureFormed() && running;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(
            ItemStack stack,
            World world,
            List<String> tooltip,
            boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format(getMetaName() + ".tooltip"));
    }

    protected ITextComponent statusLine(String trip, String state) {
        TextFormatting color = isActive() ? TextFormatting.GREEN : TextFormatting.YELLOW;
        if (!trip.isEmpty()) {
            state = "trip." + trip;
            color = TextFormatting.RED;
        }
        return new TextComponentTranslation("nuclear." + state).setStyle(new Style().setColor(color));
    }

    protected abstract boolean processTick();

    @Override
    protected final void updateFormedValid() {
        boolean next = processTick();
        if (running != next) {
            running = next;
            writeCustomData(RUNNING, buf -> buf.writeBoolean(running));
        }
    }

    @Override
    public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeBoolean(running);
    }

    @Override
    public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        running = buf.readBoolean();
    }

    @Override
    public void receiveCustomData(int id, PacketBuffer buf) {
        if (id == RUNNING) {
            running = buf.readBoolean();
            scheduleRenderUpdate();
        } else super.receiveCustomData(id, buf);
    }

    protected boolean hasRotor() {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderMetaTileEntity(CCRenderState state, Matrix4 matrix, IVertexOperation[] ops) {
        super.renderMetaTileEntity(state, matrix, ops);
        if (hasRotor() && isStructureFormed()) {
            Textures.LARGE_TURBINE_ROTOR_RENDERER.renderSided(
                    state, matrix, ops, getFrontFacing(), true, true, isActive(), 0x00ffaa);
        } else
            getFrontOverlay()
                    .renderOrientedState(state, matrix, ops, getFrontFacing(), isActive(), true);
    }

    protected FluidTankList inputs;
    protected FluidTankList outputs;

    PlantController(ResourceLocation id) {
        super(id);
    }

    // VoidStudio defaults to ModularUI 2. Both targets still support GregTech's original UI.
    public boolean usesMui2() {
        return false;
    }

    @Override
    public boolean shouldShowVoidingModeButton() {
        return false;
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        inputs = new FluidTankList(true, getAbilities(MultiblockAbility.IMPORT_FLUIDS));
        outputs = new FluidTankList(true, getAbilities(MultiblockAbility.EXPORT_FLUIDS));
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        inputs = outputs = null;
        running = false;
    }

    protected boolean available(FluidStack request) {
        FluidStack found = inputs.drain(request, false);
        return found != null && found.amount == request.amount;
    }
}
