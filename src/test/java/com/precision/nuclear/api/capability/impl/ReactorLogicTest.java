package com.precision.nuclear.api.capability.impl;

import static com.precision.nuclear.api.capability.impl.SteamBalance.*;

import static org.junit.Assert.*;

import org.junit.Test;

public class ReactorLogicTest {
    private long energy(int tier, int cells, int insertion, boolean fast, int ticks) {
        ReactorLogic r = new ReactorLogic(tier);

        r.setLoad(r.contribution(tier, cells, insertion) * ReactorLogic.SLOTS[tier]);
        r.restore(ReactorLogic.WARMUP, 0, fast, "");
        long coolant = 0;
        for (int i = 0; i < ticks; i++) {
            coolant += r.flow();
            r.advance();
        }
        return coolant * EXPANSION / (fast ? 1 : 2);
    }

    @Test
    public void ratedOutputAndRodSizes() {
        for (int tier = 0; tier < 3; tier++) {
            long full = 100L * ReactorLogic.POWER[tier];
            assertEquals(full, energy(tier, 4, 10, false, 100));
            assertEquals(full / 2, energy(tier, 2, 10, false, 100));
            assertEquals(full / 4, energy(tier, 1, 10, false, 100));
            assertEquals(full / 2, energy(tier, 4, 5, false, 100));
            assertEquals(0, energy(tier, 4, 0, true, 100));
        }
    }

    @Test
    public void fastModeDoublesRateAndWear() {
        for (int tier = 0; tier < 3; tier++) {
            ReactorLogic r = new ReactorLogic(tier);
            assertEquals(120000, ReactorLogic.LIFE / r.wear(10));
            r.setFast(true);
            assertEquals(60000, ReactorLogic.LIFE / r.wear(10));
            assertEquals(energy(tier, 4, 10, false, 120000), energy(tier, 4, 10, true, 60000));
        }
    }

    @Test
    public void fuelTierAndEmptyHatches() {
        ReactorLogic r = new ReactorLogic(1);
        assertTrue(r.contribution(2, 4, 10) < 0);
        r.setLoad(r.contribution(1, 4, 10));
        assertEquals(1.0 / 9, r.fraction(), 1e-9);
        assertTrue(r.contribution(0, 4, 10) < r.contribution(1, 4, 10));
    }

    @Test
    public void heatAndTrip() {
        ReactorLogic r = new ReactorLogic(0);
        r.setLoad(r.contribution(0, 4, 10));
        assertEquals(0, r.flow());
        for (int i = 0; i < 2000; i++) r.advance();
        assertEquals(ReactorLogic.WARMUP, r.heat());
        r.stop("coolant");
        for (int i = 0; i < 2000; i++) r.cool();
        assertEquals(0, r.heat());
        assertEquals("coolant", r.trip());
        r.reset();
        assertTrue(r.trip().isEmpty());
    }

    @Test
    public void noExtraEnergyOrWaterFromPlasma() {
        assertEquals(40 * 2048, HELIUM_BATCH * (PLASMA_EU - SUPER_EU));
        assertEquals(0, HELIUM_BATCH % EXPANSION);
    }
}
