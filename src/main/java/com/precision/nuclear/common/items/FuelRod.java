package com.precision.nuclear.common.items;

import com.precision.nuclear.NuclearModule;
import com.precision.nuclear.api.capability.impl.ReactorLogic;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.List;

public final class FuelRod extends Item {
    public final FuelType type;
    public final int cells;
    public final Item spent;

    FuelRod(FuelType type, int cells, String name) {
        this.type = type;
        this.cells = cells;
        setRegistryName(NuclearModule.id(name));
        setTranslationKey("nuclear." + name);
        setCreativeTab(CreativeTabs.MATERIALS);
        setMaxStackSize(1);
        spent =
                new Item()
                        .setTranslationKey("nuclear.spent_" + name)
                        .setCreativeTab(CreativeTabs.MATERIALS);
        spent.setRegistryName(NuclearModule.id("spent_" + name));
    }

    public static int wear(ItemStack stack) {
        return stack.hasTagCompound() ? stack.getTagCompound().getInteger("Wear") : 0;
    }

    @Override
    public void addInformation(
            ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        int remaining = ReactorLogic.LIFE - wear(stack);
        tooltip.add(I18n.format("nuclear.rod.load", cells * 25));
        tooltip.add(I18n.format("nuclear.rod.life", remaining / 200, remaining / 400));
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return wear(stack) > 0;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return (double) wear(stack) / ReactorLogic.LIFE;
    }
}
