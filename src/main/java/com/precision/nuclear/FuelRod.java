package com.precision.nuclear;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

final class FuelRod extends Item {
    final int tier;
    final int cells;
    final Item spent;

    FuelRod(int tier, int cells, String name) {
        this.tier = tier;
        this.cells = cells;
        setRegistryName(NuclearModule.id(name));
        setTranslationKey("nuclear." + name);
        setCreativeTab(CreativeTabs.MATERIALS);
        setMaxStackSize(1);
        spent = new Item().setTranslationKey("nuclear.spent_" + name).setCreativeTab(CreativeTabs.MATERIALS);
        spent.setRegistryName(NuclearModule.id("spent_" + name));
    }

    static int wear(ItemStack stack) {
        return stack.hasTagCompound() ? stack.getTagCompound().getInteger("Wear") : 0;
    }

    @Override public boolean showDurabilityBar(ItemStack stack) { return wear(stack) > 0; }
    @Override public double getDurabilityForDisplay(ItemStack stack) { return (double) wear(stack) / ReactorLogic.LIFE; }
}
