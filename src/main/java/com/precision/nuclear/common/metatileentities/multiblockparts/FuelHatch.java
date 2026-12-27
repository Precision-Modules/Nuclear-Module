package com.precision.nuclear.common.metatileentities.multiblockparts;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;

import com.precision.nuclear.api.capability.impl.ReactorLogic;
import com.precision.nuclear.api.gui.NuclearGuiTextures;
import com.precision.nuclear.api.textures.NuclearTextures;
import com.precision.nuclear.common.items.FuelRod;
import com.precision.nuclear.common.items.FuelType;

import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.AdvancedTextWidget;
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
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;

public final class FuelHatch extends MetaTileEntityMultiblockPart {
    private static final int VISUAL = 501;
    private int level;

    public int getLevel() {
        return level;
    }

    private int visual;

    public FuelHatch(ResourceLocation id) {
        super(id, 4);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity holder) {
        return new FuelHatch(metaTileEntityId);
    }

    @Override
    protected IItemHandlerModifiable createImportItemHandler() {
        return new ItemStackHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.getItem() instanceof FuelRod;
            }

            // Forge 1.12's ItemStackHandler.insertItem does not consult isItemValid.
            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return isItemValid(slot, stack) ? super.insertItem(slot, stack, simulate) : stack;
            }

            @Override
            protected void onContentsChanged(int slot) {
                if (getWorld() == null || getWorld().isRemote) return;
                markDirty();
                writeCustomData(VISUAL, buf -> buf.writeByte(appearance()));
            }
        };
    }

    public FuelRod rod() {
        ItemStack stack = importItems.getStackInSlot(0);
        return stack.getItem() instanceof FuelRod ? (FuelRod) stack.getItem() : null;
    }

    public void burn(int amount) {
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

    public void adjust(int delta) {
        level = Math.max(0, Math.min(10, level + delta));
        markDirty();
    }

    @Override
    protected ModularUI createUI(EntityPlayer player) {
        return ModularUI.builder(NuclearGuiTextures.ROD_HATCH_BACKGROUND, 176, 166)
                .widget(
                        new AdvancedTextWidget(
                                7,
                                10,
                                lines -> {
                                    lines.add(new TextComponentTranslation("nuclear.insertion"));
                                    lines.add(
                                            new TextComponentTranslation(
                                                    "nuclear.percent", level * 10));
                                },
                                0x303030))
                .widget(
                        new AdvancedTextWidget(
                                111,
                                10,
                                lines -> {
                                    if (rod() == null) return;
                                    int remaining =
                                            ReactorLogic.LIFE
                                                    - FuelRod.wear(importItems.getStackInSlot(0));
                                    lines.add(new TextComponentTranslation("nuclear.remaining"));
                                    lines.add(
                                            new TextComponentTranslation(
                                                    "nuclear.percent",
                                                    remaining * 100 / ReactorLogic.LIFE));
                                },
                                0x303030))
                .slot(importItems, 0, 89, 7, NuclearGuiTextures.ROD_SLOT)
                .widget(
                        new ClickButtonWidget(
                                        69, 7, 18, 18, "", c -> adjust(c.isShiftClick ? -10 : -1))
                                .setButtonTexture(NuclearGuiTextures.ROD_UP_BUTTON)
                                .setTooltipText("nuclear.up"))
                .widget(
                        new ClickButtonWidget(
                                        69, 61, 18, 18, "", c -> adjust(c.isShiftClick ? 10 : 1))
                                .setButtonTexture(NuclearGuiTextures.ROD_DOWN_BUTTON)
                                .setTooltipText("nuclear.down"))
                .widget(
                        new ProgressWidget(() -> level / 10.0, 89, 26, 17, 52)
                                .setProgressBar(
                                        null,
                                        NuclearGuiTextures.ROD_LEVEL,
                                        ProgressWidget.MoveType.VERTICAL_DOWNWARDS))
                .bindPlayerInventory(player.inventory)
                .build(getHolder(), player);
    }

    private int appearance() {
        FuelRod rod = rod();
        return rod == null ? 0 : rod.cells | (rod.type.tier << 3);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderMetaTileEntity(CCRenderState state, Matrix4 matrix, IVertexOperation[] ops) {
        super.renderMetaTileEntity(state, matrix, ops);
        NuclearTextures.ROD_HATCH.renderSided(
                state, matrix, ops, visual & 7, FuelType.values()[visual >> 3].color);
    }

    @Override
    public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeByte(appearance());
    }

    @Override
    public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        visual = buf.readByte();
    }

    @Override
    public void receiveCustomData(int id, PacketBuffer buf) {
        if (id == VISUAL) {
            visual = buf.readByte();
            scheduleRenderUpdate();
        } else super.receiveCustomData(id, buf);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Insertion", level);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        level = Math.max(0, Math.min(10, tag.getInteger("Insertion")));
    }
}
