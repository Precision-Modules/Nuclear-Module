package com.precision.nuclear.api.capability.impl;

/** Thermal accounting in normal coolant units. Super coolant carries twice the energy. */
public final class ReactorLogic {
    public static final int LIFE = 120_000 * 10;
    public static final int[] POWER = {8192, 131072, 524288};
    public static final int[] SLOTS = {1, 9, 25};
    public static final int WARMUP = 1200;
    // Four cells at ten insertion steps, with two extra bits for lower-tier fuel.
    private static final int FULL_SLOT = 4 * 10 * 4;
    private static final int EU_PER_COOLANT = SteamBalance.EXPANSION / 2;
    private final int tier;
    private final long denominator;
    private int heat;
    private long remainder;
    private int load;
    private boolean fast;
    private String trip = "";

    public ReactorLogic(int tier) {
        this.tier = tier;
        denominator = (long) SLOTS[tier] * FULL_SLOT * WARMUP * EU_PER_COOLANT;
    }

    public int heat() {
        return heat;
    }

    public long remainder() {
        return remainder;
    }

    public boolean fast() {
        return fast;
    }

    public boolean loaded() {
        return load > 0;
    }

    public String trip() {
        return trip;
    }

    public void stop(String cause) {
        trip = cause;
    }

    public void setLoad(int load) {
        this.load = load;
    }

    public void setFast(boolean fast) {
        this.fast = fast;
    }

    public void restore(int heat, long remainder, boolean fast, String trip) {
        this.heat = Math.max(0, Math.min(WARMUP, heat));
        this.remainder = Math.max(0L, Math.min(denominator - 1, remainder));
        this.fast = fast;
        this.trip = trip;
    }

    public int contribution(int fuel, int cells, int level) {
        if (fuel > tier) return -1;
        return cells * level * 4 >> (tier - fuel);
    }

    public int wear(int level) {
        return level * (fast ? 2 : 1);
    }

    public double fraction() {
        return load / ((double) FULL_SLOT * SLOTS[tier]);
    }

    private long budget() {
        return remainder + (long) POWER[tier] * load * heat;
    }

    public int flow() {
        return (int) (budget() / denominator);
    }

    public void advance() {
        remainder = budget() % denominator;
        if (heat < WARMUP) heat++;
    }

    public void cool() {
        if (heat > 0) heat--;
    }

    public void reset() {
        trip = "";
    }
}
