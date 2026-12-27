package com.precision.nuclear.common.metatileentities.multiblocks;

import static com.precision.nuclear.common.metatileentities.NuclearMetaTileEntities.*;

import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IRecipeRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;

@JEIPlugin
public final class JeiSmoke implements IModPlugin {
    static volatile boolean verified;

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        IRecipeRegistry registry = runtime.getRecipeRegistry();
        check(registry, REACTOR_EV, 2, 3);
        check(registry, HEAT_EXCHANGER, 4, 1);
        check(registry, ADVANCED_HEAT_EXCHANGER, 1, 1);
        check(registry, SUPERHEATED_TURBINE, 1, 1);
        check(registry, PLASMA_TURBINE, 1, 1);
        verified = true;
    }

    private static void check(
            IRecipeRegistry registry, PlantController machine, int recipes, int catalysts) {
        String uid = machine.metaTileEntityId.toString();
        IRecipeCategory<?> category = registry.getRecipeCategory(uid);
        if (category == null
                || registry.getRecipeWrappers(category).size() != recipes
                || registry.getRecipeCatalysts(category).size() != catalysts)
            throw new AssertionError("JEI registration for " + uid);
        checkLayouts(registry, category);
    }

    private static <T extends IRecipeWrapper> void checkLayouts(
            IRecipeRegistry registry, IRecipeCategory<T> category) {
        IFocus<?> focus = registry.createFocus(IFocus.Mode.INPUT, registry.getRecipeCatalysts(category).get(0));
        for (T recipe : registry.getRecipeWrappers(category)) {
            if (registry.createRecipeLayoutDrawable(category, recipe, focus) == null)
                throw new AssertionError("Missing JEI layout " + category.getUid());
        }
    }
}
