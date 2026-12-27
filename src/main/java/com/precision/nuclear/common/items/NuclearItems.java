package com.precision.nuclear.common.items;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.color.ItemColors;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.IForgeRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class NuclearItems {
    private NuclearItems() {}

    private static final List<FuelRod> rods = new ArrayList<>();
    public static final List<FuelRod> RODS = Collections.unmodifiableList(rods);

    public static void register(IForgeRegistry<Item> registry) {
        for (FuelType type : FuelType.values()) {
            registerRod(registry, type, 1, "single");
            registerRod(registry, type, 2, "dual");
            registerRod(registry, type, 4, "quad");
        }
    }

    private static void registerRod(
            IForgeRegistry<Item> registry, FuelType type, int cells, String size) {
        FuelRod rod = new FuelRod(type, cells, size + "_" + type.id + "_rod");
        rods.add(rod);
        registry.registerAll(rod, rod.spent);
    }

    @SideOnly(Side.CLIENT)
    public static void registerItemModels() {
        for (FuelRod rod : RODS) {
            for (Item item : new Item[] {rod, rod.spent}) {
                ModelLoader.setCustomModelResourceLocation(
                        item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public static void registerColors(ItemColors colors) {
        for (FuelRod rod : RODS) {
            colors.registerItemColorHandler((stack, layer) -> rod.type.color, rod);
            colors.registerItemColorHandler((stack, layer) -> 0x79797b, rod.spent);
        }
    }
}
