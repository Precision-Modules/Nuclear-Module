package com.precision.nuclear.integration.jei;

import static com.precision.nuclear.common.metatileentities.NuclearMetaTileEntities.REACTOR_EV;

import com.precision.nuclear.NuclearModule;

import gregtech.api.metatileentity.MetaTileEntity;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;

import net.minecraft.client.resources.I18n;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

final class ThermalCategory implements IRecipeCategory<ThermalRecipe> {
    private final MetaTileEntity machine;
    private final IDrawable background;
    private final IDrawable icon;

    ThermalCategory(IGuiHelper gui, MetaTileEntity machine) {
        this.machine = machine;
        background = gui.createBlankDrawable(158, 64);
        icon = gui.createDrawableIngredient(machine.getStackForm());
    }

    static String uid(MetaTileEntity machine) {
        return machine.metaTileEntityId.toString();
    }

    @Override
    public String getUid() {
        return uid(machine);
    }

    @Override
    public String getTitle() {
        return I18n.format(
                machine == REACTOR_EV ? "nuclear.jei.reactor" : machine.getMetaFullName());
    }

    @Override
    public String getModName() {
        return NuclearModule.NAME;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayout layout, ThermalRecipe recipe, IIngredients ingredients) {
        IGuiFluidStackGroup slots = layout.getFluidStacks();
        init(slots, true, recipe.inputs);
        init(slots, false, recipe.outputs);
        slots.set(ingredients);
    }

    private static void init(IGuiFluidStackGroup slots, boolean input, List<FluidStack> fluids) {
        for (int i = 0; i < fluids.size(); i++) {
            slots.init(
                    (input ? 0 : 2) + i,
                    input,
                    ThermalRecipe.x(input, fluids.size(), i),
                    3,
                    16,
                    26,
                    fluids.get(i).amount,
                    true,
                    null);
        }
    }
}
