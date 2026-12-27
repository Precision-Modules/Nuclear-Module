package com.precision.nuclear;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;
import gregtech.api.capability.impl.FluidTankList;
import gregtech.client.renderer.texture.Textures;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockWithDisplayBase;
import gregtech.api.pattern.PatternMatchContext;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

abstract class PlantController extends MultiblockWithDisplayBase {
    private static final int RUNNING = 502;
    private boolean running;

    @Override public boolean isActive() { return isStructureFormed() && running; }

    protected abstract boolean processTick();

    @Override protected final void updateFormedValid() {
        boolean next = processTick();
        if (running != next) {
            running = next;
            writeCustomData(RUNNING, buf -> buf.writeBoolean(running));
        }
    }

    @Override public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeBoolean(running);
    }

    @Override public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        running = buf.readBoolean();
    }

    @Override public void receiveCustomData(int id, PacketBuffer buf) {
        if (id == RUNNING) {
            running = buf.readBoolean();
            scheduleRenderUpdate();
        } else super.receiveCustomData(id, buf);
    }

    protected boolean hasRotor() { return false; }

    @SideOnly(Side.CLIENT)
    @Override public void renderMetaTileEntity(CCRenderState state, Matrix4 matrix, IVertexOperation[] ops) {
        super.renderMetaTileEntity(state, matrix, ops);
        if (hasRotor() && isStructureFormed()) {
            Textures.LARGE_TURBINE_ROTOR_RENDERER.renderSided(state, matrix, ops, getFrontFacing(),
                    true, true, isActive(), 0x00ffaa);
        } else Textures.QUANTUM_TANK_OVERLAY.renderSided(getFrontFacing(), state, matrix, ops);
    }

    protected FluidTankList inputs;
    protected FluidTankList outputs;

    PlantController(ResourceLocation id) {
        super(id);
    }

    // VoidStudio defaults to ModularUI 2. Both targets still support GregTech's original UI.
    public boolean usesMui2() { return false; }

    @Override
    public boolean shouldShowVoidingModeButton() { return false; }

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
    }

    protected boolean available(FluidStack request) {
        FluidStack found = inputs.drain(request, false);
        return found != null && found.amount == request.amount;
    }
}
