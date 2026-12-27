package com.precision.nuclear;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.ClickButtonWidget;
import gregtech.api.gui.widgets.ProgressWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityMultiblockPart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;

final class FuelHatch extends MetaTileEntityMultiblockPart {
    private static final int VISUAL = 501;
    int level;
    private int visual;

    FuelHatch(ResourceLocation id) { super(id, 4); }
    @Override public MetaTileEntity createMetaTileEntity(IGregTechTileEntity holder) {
        return new FuelHatch(metaTileEntityId);
    }

    @Override protected IItemHandlerModifiable createImportItemHandler() {
        return new ItemStackHandler(1) {
            @Override public int getSlotLimit(int slot) { return 1; }
            @Override public boolean isItemValid(int slot, ItemStack stack) {
                return stack.getItem() instanceof FuelRod;
            }
            // Forge 1.12's ItemStackHandler.insertItem does not consult isItemValid.
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return isItemValid(slot, stack) ? super.insertItem(slot, stack, simulate) : stack;
            }
            @Override protected void onContentsChanged(int slot) {
                if (getWorld() == null || getWorld().isRemote) return;
                markDirty();
                writeCustomData(VISUAL, buf -> buf.writeByte(appearance()));
            }
        };
    }

    FuelRod rod() {
        ItemStack stack = importItems.getStackInSlot(0);
        return stack.getItem() instanceof FuelRod ? (FuelRod) stack.getItem() : null;
    }

    void burn(int amount) {
        FuelRod rod = rod();
        if (rod == null || amount == 0) return;
        ItemStack stack = importItems.getStackInSlot(0);
        int wear = FuelRod.wear(stack) + amount;
        if (wear >= ReactorLogic.LIFE) importItems.setStackInSlot(0, new ItemStack(rod.spent));
        else {
            if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound().setInteger("Wear", wear);
        }
        markDirty();
    }

    void adjust(int delta) {
        level = Math.max(0, Math.min(10, level + delta));
        markDirty();
    }

    @Override protected ModularUI createUI(EntityPlayer player) {
        return ModularUI.builder(NuclearGui.ROD_HATCH_BACKGROUND, 176, 166)
                .slot(importItems, 0, 89, 7, NuclearGui.ROD_SLOT)
                .widget(new ClickButtonWidget(69, 7, 18, 18, "", c -> adjust(c.isShiftClick ? -10 : -1))
                        .setButtonTexture(NuclearGui.ROD_UP_BUTTON))
                .widget(new ClickButtonWidget(69, 61, 18, 18, "", c -> adjust(c.isShiftClick ? 10 : 1))
                        .setButtonTexture(NuclearGui.ROD_DOWN_BUTTON))
                .widget(new ProgressWidget(() -> level / 10.0, 89, 26, 17, 52)
                        .setProgressBar(null, NuclearGui.ROD_LEVEL, ProgressWidget.MoveType.VERTICAL_DOWNWARDS))
                .bindPlayerInventory(player.inventory).build(getHolder(), player);
    }

    private int appearance() {
        FuelRod rod = rod();
        return rod == null ? 0 : rod.cells | (rod.tier == 1 ? 8 : 0);
    }

    @Override public void renderMetaTileEntity(CCRenderState state, Matrix4 matrix, IVertexOperation[] ops) {
        super.renderMetaTileEntity(state, matrix, ops);
        NuclearModule.renderer.renderSided(state, matrix, ops, visual != 0, visual & 7, visual >= 8);
    }

    @Override public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeByte(appearance());
    }

    @Override public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        visual = buf.readByte();
    }

    @Override public void receiveCustomData(int id, PacketBuffer buf) {
        if (id == VISUAL) {
            visual = buf.readByte();
            scheduleRenderUpdate();
        } else super.receiveCustomData(id, buf);
    }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Insertion", level);
        return tag;
    }

    @Override public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        level = Math.max(0, Math.min(10, tag.getInteger("Insertion")));
    }
}
