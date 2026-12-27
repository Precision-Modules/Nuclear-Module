package com.precision.nuclear.loaders.recipes;

import static com.precision.nuclear.common.metatileentities.NuclearMetaTileEntities.*;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gregtech.common.items.MetaItems.*;

import com.precision.nuclear.common.blocks.BlockNuclearCasing.Casings;
import com.precision.nuclear.common.blocks.NuclearBlocks;
import com.precision.nuclear.common.fluids.NuclearFluids;
import com.precision.nuclear.common.items.FuelRod;
import com.precision.nuclear.common.items.FuelType;
import com.precision.nuclear.common.items.NuclearItems;

import gregtech.api.recipes.RecipeBuilder;
import gregtech.api.unification.material.MarkerMaterials.Tier;
import gregtech.api.unification.material.Material;
import gregtech.common.metatileentities.MetaTileEntities;

import net.minecraftforge.fluids.FluidStack;

public final class NuclearRecipeLoader {
    private NuclearRecipeLoader() {}

    public static void init() {
        casings();
        reactors();
        hatches();
        steamMachines();
        coolants();
        for (FuelRod rod : NuclearItems.RODS) fuel(rod);
    }

    private static RecipeBuilder<?> assembler(int tier, int ticks) {
        return ASSEMBLER_RECIPES.recipeBuilder().duration(ticks).EUt(VA[tier]);
    }

    private static void casings() {
        for (Casings type : Casings.values()) {
            Material metal = type == Casings.REACTOR ? Titanium : TungstenSteel;
            assembler(HV, 100)
                    .input(plate, metal, 6)
                    .input(frameGt, StainlessSteel)
                    .circuitMeta(17)
                    .outputs(NuclearBlocks.CASING.getItemVariant(type, 2))
                    .buildAndRegister();
        }
    }

    private static void reactors() {
        assembler(EV, 400)
                .input(MetaTileEntities.HULL[EV])
                .input(circuit, Tier.EV, 2)
                .input(plate, Titanium, 4)
                .input(SENSOR_EV)
                .input(ELECTRIC_PISTON_EV, 2)
                .output(REACTOR_EV)
                .buildAndRegister();
        assembler(LuV, 400)
                .input(MetaTileEntities.HULL[LuV])
                .input(circuit, Tier.LuV, 2)
                .input(plate, TungstenSteel, 4)
                .input(SENSOR_LuV)
                .input(ELECTRIC_PISTON_LUV, 2)
                .output(REACTOR_LUV)
                .buildAndRegister();
        assembler(ZPM, 400)
                .input(MetaTileEntities.HULL[ZPM])
                .input(circuit, Tier.ZPM, 2)
                .input(plate, NaquadahAlloy, 4)
                .input(SENSOR_ZPM)
                .input(ELECTRIC_PISTON_ZPM, 2)
                .output(REACTOR_ZPM)
                .buildAndRegister();
    }

    private static void hatches() {
        assembler(EV, 200)
                .input(MetaTileEntities.HULL[EV])
                .input(ROBOT_ARM_EV)
                .input(circuit, Tier.EV)
                .input(plate, Titanium, 2)
                .output(FUEL_HATCH)
                .buildAndRegister();
        assembler(EV, 200)
                .input(MetaTileEntities.FLUID_IMPORT_HATCH[EV])
                .input(ELECTRIC_PUMP_EV, 2)
                .input(circuit, Tier.EV)
                .input(plate, Titanium, 4)
                .output(PROCESS_INPUT)
                .buildAndRegister();
        assembler(EV, 200)
                .input(MetaTileEntities.FLUID_EXPORT_HATCH[EV])
                .input(ELECTRIC_PUMP_EV, 2)
                .input(circuit, Tier.EV)
                .input(plate, Titanium, 4)
                .output(PROCESS_OUTPUT)
                .buildAndRegister();
    }

    private static void steamMachines() {
        assembler(EV, 400)
                .input(MetaTileEntities.HULL[EV])
                .input(circuit, Tier.EV, 2)
                .input(ELECTRIC_PUMP_EV, 2)
                .input(pipeNormalFluid, Titanium, 4)
                .output(HEAT_EXCHANGER)
                .buildAndRegister();
        assembler(ZPM, 400)
                .input(MetaTileEntities.HULL[ZPM])
                .input(circuit, Tier.ZPM, 2)
                .input(ELECTRIC_PUMP_ZPM, 2)
                .input(pipeNormalFluid, TungstenSteel, 4)
                .input(FIELD_GENERATOR_ZPM)
                .output(ADVANCED_HEAT_EXCHANGER)
                .buildAndRegister();
        assembler(LuV, 400)
                .input(MetaTileEntities.HULL[LuV])
                .input(circuit, Tier.LuV, 2)
                .input(ELECTRIC_MOTOR_LuV, 2)
                .input(rotor, Titanium, 2)
                .input(gear, TungstenSteel)
                .output(SUPERHEATED_TURBINE)
                .buildAndRegister();
        assembler(ZPM, 400)
                .input(MetaTileEntities.HULL[ZPM])
                .input(circuit, Tier.ZPM, 2)
                .input(ELECTRIC_MOTOR_ZPM, 2)
                .input(rotor, TungstenSteel, 2)
                .input(FIELD_GENERATOR_ZPM)
                .output(PLASMA_TURBINE)
                .buildAndRegister();
    }

    private static void coolants() {
        MIXER_RECIPES
                .recipeBuilder()
                .input(dust, Graphite)
                .circuitMeta(14)
                .fluidInputs(DistilledWater.getFluid(1000))
                .fluidOutputs(new FluidStack(NuclearFluids.COOLANT, 1000))
                .duration(100)
                .EUt(VA[HV])
                .buildAndRegister();
        MIXER_RECIPES
                .recipeBuilder()
                .input(dust, Tungsten)
                .circuitMeta(15)
                .fluidInputs(new FluidStack(NuclearFluids.COOLANT, 1000), Helium.getFluid(1000))
                .fluidOutputs(new FluidStack(NuclearFluids.SUPER, 1000))
                .duration(200)
                .EUt(VA[LuV])
                .buildAndRegister();
    }

    private static void fuel(FuelRod rod) {
        int cells = rod.cells;
        boolean naquadah = rod.type == FuelType.NAQUADAH;
        Material fuel = naquadah ? Naquadah : Uranium238;
        int tier = naquadah ? ZPM : rod.type == FuelType.MOX ? LuV : EV;
        Material casing =
                naquadah ? NaquadahAlloy : rod.type == FuelType.MOX ? TungstenSteel : Titanium;
        RecipeBuilder<?> recipe =
                assembler(tier, 200 * cells)
                        .input(plate, casing, cells)
                        .input(dust, fuel, (naquadah ? 4 : 3) * cells);
        if (!naquadah)
            recipe.input(dust, rod.type == FuelType.URANIUM ? Uranium235 : Plutonium239, cells);
        recipe.circuitMeta(cells).output(rod).buildAndRegister();
        CENTRIFUGE_RECIPES
                .recipeBuilder()
                .input(rod.spent)
                .output(dust, fuel, cells)
                .duration(400 * cells)
                .EUt(VA[HV])
                .buildAndRegister();
    }
}
