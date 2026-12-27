package com.precision.nuclear.integration.jei;

import static com.precision.nuclear.api.capability.impl.SteamBalance.*;
import static com.precision.nuclear.common.metatileentities.NuclearMetaTileEntities.*;

import com.precision.nuclear.common.fluids.NuclearFluids;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.unification.material.Materials;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;

import net.minecraftforge.fluids.FluidStack;

import java.util.Arrays;

@JEIPlugin
public final class NuclearJeiPlugin implements IModPlugin {
    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        for (MetaTileEntity machine :
                new MetaTileEntity[] {
                    REACTOR_EV,
                    HEAT_EXCHANGER,
                    ADVANCED_HEAT_EXCHANGER,
                    SUPERHEATED_TURBINE,
                    PLASMA_TURBINE
                }) {
            registry.addRecipeCategories(
                    new ThermalCategory(registry.getJeiHelpers().getGuiHelper(), machine));
        }
    }

    @Override
    public void register(IModRegistry registry) {
        register(
                registry,
                REACTOR_EV,
                new ThermalRecipe(
                        "normal",
                        new FluidStack(NuclearFluids.COOLANT, 1),
                        new FluidStack(NuclearFluids.HOT, 1)),
                new ThermalRecipe(
                        "fast",
                        new FluidStack(NuclearFluids.SUPER, 1),
                        new FluidStack(NuclearFluids.HOT_SUPER, 1)));
        registry.addRecipeCatalyst(REACTOR_LUV.getStackForm(), ThermalCategory.uid(REACTOR_EV));
        registry.addRecipeCatalyst(REACTOR_ZPM.getStackForm(), ThermalCategory.uid(REACTOR_EV));
        register(
                registry,
                HEAT_EXCHANGER,
                exchange(false, Materials.Water.getFluid(1)),
                exchange(false, Materials.DistilledWater.getFluid(1)),
                exchange(true, Materials.Water.getFluid(1)),
                exchange(true, Materials.DistilledWater.getFluid(1)));
        register(
                registry,
                ADVANCED_HEAT_EXCHANGER,
                new ThermalRecipe(
                        "plasma",
                        Arrays.asList(
                                new FluidStack(NuclearFluids.STEAM, HELIUM_BATCH),
                                Materials.Helium.getPlasma(1)),
                        Arrays.asList(
                                new FluidStack(NuclearFluids.PLASMA, HELIUM_BATCH),
                                Materials.Helium.getFluid(1))));
        register(
                registry,
                SUPERHEATED_TURBINE,
                new ThermalRecipe(
                        "energy",
                        new FluidStack(NuclearFluids.STEAM, EXPANSION),
                        Materials.DistilledWater.getFluid(1),
                        SUPER_EU * EXPANSION));
        register(
                registry,
                PLASMA_TURBINE,
                new ThermalRecipe(
                        "energy",
                        new FluidStack(NuclearFluids.PLASMA, EXPANSION),
                        Materials.DistilledWater.getFluid(1),
                        PLASMA_EU * EXPANSION));
    }

    private static ThermalRecipe exchange(boolean fast, FluidStack water) {
        return new ThermalRecipe(
                "exchange",
                Arrays.asList(
                        new FluidStack(fast ? NuclearFluids.HOT_SUPER : NuclearFluids.HOT, 1),
                        water),
                Arrays.asList(
                        fast
                                ? new FluidStack(NuclearFluids.STEAM, EXPANSION)
                                : Materials.Steam.getFluid(EXPANSION),
                        new FluidStack(fast ? NuclearFluids.SUPER : NuclearFluids.COOLANT, 1)));
    }

    private static void register(
            IModRegistry registry, MetaTileEntity machine, ThermalRecipe... recipes) {
        String uid = ThermalCategory.uid(machine);
        registry.addRecipes(Arrays.asList(recipes), uid);
        registry.addRecipeCatalyst(machine.getStackForm(), uid);
    }
}
