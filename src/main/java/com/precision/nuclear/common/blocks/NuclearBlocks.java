package com.precision.nuclear.common.blocks;

import com.precision.nuclear.NuclearModule;

import gregtech.api.block.VariantItemBlock;
import gregtech.common.blocks.MetaBlocks;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.IForgeRegistry;

public final class NuclearBlocks {
    private NuclearBlocks() {}

    public static BlockNuclearCasing CASING;

    public static void register(IForgeRegistry<Block> registry) {
        CASING = new BlockNuclearCasing();
        registry.register(CASING.setRegistryName(NuclearModule.id("casing")));
    }

    public static void registerItems(IForgeRegistry<Item> registry) {
        registry.register(new VariantItemBlock<>(CASING).setRegistryName(CASING.getRegistryName()));
    }

    @SideOnly(Side.CLIENT)
    public static void registerItemModels() {
        for (IBlockState state : CASING.getBlockState().getValidStates()) {
            ModelLoader.setCustomModelResourceLocation(
                    Item.getItemFromBlock(CASING),
                    CASING.getMetaFromState(state),
                    new ModelResourceLocation(
                            CASING.getRegistryName(),
                            MetaBlocks.statePropertiesToString(state.getProperties())));
        }
    }
}
