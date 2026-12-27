package com.precision.nuclear.common.metatileentities.multiblockparts;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityFluidHatch;

import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidTank;

import java.util.List;

/** High-volume port for the steam and coolant loops, using GT's locking and auto-transfer UI. */
public final class ProcessHatch extends MetaTileEntityFluidHatch {
    private static final int CAPACITY = 2_000_000_000;
    private final boolean output;

    public ProcessHatch(ResourceLocation id, boolean output) {
        super(id, 6, output);
        this.output = output;
        ((FluidTank) (output ? exportFluids : importFluids).getTankAt(0).getDelegate())
                .setCapacity(CAPACITY);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity holder) {
        return new ProcessHatch(metaTileEntityId, output);
    }

    @Override
    public void addInformation(ItemStack stack, World world, List<String> lines, boolean advanced) {
        lines.add(I18n.format("gregtech.universal.tooltip.fluid_storage_capacity", CAPACITY));
    }
}
