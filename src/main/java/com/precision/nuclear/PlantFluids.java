package com.precision.nuclear;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

final class PlantFluids {
    static final Fluid COOLANT = fluid("reactor_coolant", 0x4683cf, 300);
    static final Fluid HOT = fluid("hot_reactor_coolant", 0xf79f45, 500);
    static final Fluid SUPER = fluid("reactor_super_coolant", 0x37e5c8, 300);
    static final Fluid HOT_SUPER = fluid("hot_reactor_super_coolant", 0xff5850, 900);
    static final Fluid STEAM = fluid("nuclear_superheated_steam", 0xeeeeee, 603).setGaseous(true);
    static final Fluid PLASMA = fluid("nuclear_plasma_steam", 0xe79bff, 1500).setGaseous(true);

    private static Fluid fluid(String name, int color, int temperature) {
        Fluid fluid = new Fluid(name, new ResourceLocation("blocks/water_still"),
                new ResourceLocation("blocks/water_flow")).setColor(0xff000000 | color).setTemperature(temperature);
        if (!FluidRegistry.registerFluid(fluid)) throw new IllegalStateException("Duplicate fluid " + name);
        FluidRegistry.addBucketForFluid(fluid);
        return fluid;
    }

    static void init() {}
}
