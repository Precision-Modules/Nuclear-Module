package com.precision.nuclear.common.metatileentities;

import static com.precision.nuclear.NuclearModule.id;

import static gregtech.common.metatileentities.MetaTileEntities.registerMetaTileEntity;

import com.precision.nuclear.common.metatileentities.multiblockparts.FuelHatch;
import com.precision.nuclear.common.metatileentities.multiblockparts.ProcessHatch;
import com.precision.nuclear.common.metatileentities.multiblocks.*;

public final class NuclearMetaTileEntities {
    private NuclearMetaTileEntities() {}

    public static FuelHatch FUEL_HATCH;
    public static ProcessHatch PROCESS_INPUT, PROCESS_OUTPUT;
    public static NuclearReactor REACTOR_EV, REACTOR_LUV, REACTOR_ZPM;
    public static HeatExchanger HEAT_EXCHANGER, ADVANCED_HEAT_EXCHANGER;
    public static SteamTurbine SUPERHEATED_TURBINE, PLASMA_TURBINE;

    public static void init() {
        FUEL_HATCH = registerMetaTileEntity(11200, new FuelHatch(id("fuel_hatch")));
        PROCESS_INPUT = registerMetaTileEntity(11201, new ProcessHatch(id("process_in"), false));
        PROCESS_OUTPUT = registerMetaTileEntity(11202, new ProcessHatch(id("process_out"), true));
        REACTOR_EV = registerMetaTileEntity(11203, new NuclearReactor(id("reactor1"), 0));
        REACTOR_LUV = registerMetaTileEntity(11204, new NuclearReactor(id("reactor2"), 1));
        REACTOR_ZPM = registerMetaTileEntity(11205, new NuclearReactor(id("reactor3"), 2));
        HEAT_EXCHANGER =
                registerMetaTileEntity(11206, new HeatExchanger(id("heat_exchanger"), false));
        ADVANCED_HEAT_EXCHANGER =
                registerMetaTileEntity(
                        11207, new HeatExchanger(id("advanced_heat_exchanger"), true));
        SUPERHEATED_TURBINE =
                registerMetaTileEntity(11208, new SteamTurbine(id("superheated_turbine"), false));
        PLASMA_TURBINE =
                registerMetaTileEntity(11209, new SteamTurbine(id("plasma_turbine"), true));
    }
}
