package com.precision.nuclear.integration.jei;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fluids.FluidStack;

import java.util.Collections;
import java.util.List;

final class ThermalRecipe implements IRecipeWrapper {
    final List<FluidStack> inputs;
    final List<FluidStack> outputs;
    private final String key;
    private final Object[] parameters;

    ThermalRecipe(String key, FluidStack input, FluidStack output, Object... parameters) {
        this(key, Collections.singletonList(input), Collections.singletonList(output), parameters);
    }

    ThermalRecipe(
            String key, List<FluidStack> inputs, List<FluidStack> outputs, Object... parameters) {
        this.inputs = inputs;
        this.outputs = outputs;
        this.key = "nuclear.jei." + key;
        this.parameters = parameters;
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        ingredients.setInputs(VanillaTypes.FLUID, inputs);
        ingredients.setOutputs(VanillaTypes.FLUID, outputs);
    }

    static int x(boolean input, int count, int index) {
        return (input ? 26 : 116) + (count == 1 ? 0 : index * 34 - 17);
    }

    @Override
    public void drawInfo(Minecraft mc, int width, int height, int mouseX, int mouseY) {
        drawTanks(mc, true, inputs);
        drawTanks(mc, false, outputs);
        Gui.drawRect(67, 14, 87, 17, 0xff526470);
        for (int i = 0; i < 7; i++) Gui.drawRect(84 + i, 9 + i, 85 + i, 22 - i, 0xff526470);
        String label = I18n.format(key, parameters);
        mc.fontRenderer.drawString(
                label, (width - mc.fontRenderer.getStringWidth(label)) / 2, 49, 0x303840);
    }

    private static void drawTanks(Minecraft mc, boolean input, List<FluidStack> fluids) {
        for (int i = 0; i < fluids.size(); i++) {
            int x = x(input, fluids.size(), i);
            Gui.drawRect(x - 2, 1, x + 18, 31, 0xff45515b);
            Gui.drawRect(x - 1, 2, x + 17, 30, 0xffd9e1e4);
            String amount = fluids.get(i).amount + "L";
            mc.fontRenderer.drawString(
                    amount, x + 8 - mc.fontRenderer.getStringWidth(amount) / 2, 34, 0x303840);
        }
    }
}
