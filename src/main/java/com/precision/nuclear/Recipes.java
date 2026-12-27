package com.precision.nuclear;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.recipes.RecipeBuilder;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.common.metatileentities.MetaTileEntities;
import net.minecraftforge.fluids.FluidStack;

import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static com.precision.nuclear.NuclearModule.*;

final class Recipes {
    static void init() {
        Material[] metals = {Titanium, TungstenSteel, NaquadahAlloy};
        Material[] circuits = {MarkerMaterials.Tier.EV, MarkerMaterials.Tier.LuV, MarkerMaterials.Tier.ZPM};
        int[] tiers = {4, 6, 7};
        for (int i = 0; i < 3; i++) {
            controller(reactors[i], tiers[i], metals[i], circuits[i], 1);
            for (int j = 0; j < 3; j++) fuel(rods[i * 3 + j], metals[i], tiers[i]);
        }
        controller(fuelHatch, 4, Titanium, circuits[0], 2);
        controller(inlet, 4, Titanium, circuits[0], 3);
        controller(outlet, 4, Titanium, circuits[0], 4);
        controller(plants[0], 4, Titanium, circuits[0], 5);
        controller(plants[1], 7, NaquadahAlloy, circuits[2], 6);
        controller(plants[2], 6, TungstenSteel, circuits[1], 7);
        controller(plants[3], 7, NaquadahAlloy, circuits[2], 8);

        for (BlockCasing.Casings type : BlockCasing.Casings.values()) {
            Material metal = type == BlockCasing.Casings.REACTOR ? Titanium : TungstenSteel;
            RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder().input(plate, metal, 6).input(frameGt, StainlessSteel)
                    .circuitMeta(17).outputs(casing.getItemVariant(type, 2)).duration(100).EUt(480).buildAndRegister();
        }
        RecipeMaps.MIXER_RECIPES.recipeBuilder().input(dust, Graphite, 1).circuitMeta(14)
                .fluidInputs(DistilledWater.getFluid(1000)).fluidOutputs(new FluidStack(PlantFluids.COOLANT, 1000))
                .duration(100).EUt(480).buildAndRegister();
        RecipeMaps.MIXER_RECIPES.recipeBuilder().input(dust, Tungsten, 1).circuitMeta(15)
                .fluidInputs(new FluidStack(PlantFluids.COOLANT, 1000), Helium.getFluid(1000))
                .fluidOutputs(new FluidStack(PlantFluids.SUPER, 1000)).duration(200).EUt(30720).buildAndRegister();
    }

    private static void controller(MetaTileEntity machine, int tier, Material metal, Material circuitTier, int mode) {
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder().input(MetaTileEntities.HULL[tier])
                .input(plate, metal, 4).input(circuit, circuitTier, 2).circuitMeta(mode)
                .output(machine).duration(400).EUt(30 << (2 * (tier - 1))).buildAndRegister();
    }

    private static void fuel(FuelRod rod, Material metal, int tier) {
        int cells = rod.cells;
        Material fuel = rod.tier == 2 ? Naquadah : Uranium238;
        RecipeBuilder<?> recipe = RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .input(plate, metal, cells).input(dust, fuel, (rod.tier == 2 ? 4 : 3) * cells);
        if (rod.tier != 2) recipe.input(dust, rod.tier == 0 ? Uranium235 : Plutonium239, cells);
        recipe.circuitMeta(cells).output(rod).duration(200 * cells).EUt(30 << (2 * (tier - 1))).buildAndRegister();
        RecipeMaps.CENTRIFUGE_RECIPES.recipeBuilder().input(rod.spent).output(dust, fuel, cells)
                .duration(400 * cells).EUt(480).buildAndRegister();
    }
}
