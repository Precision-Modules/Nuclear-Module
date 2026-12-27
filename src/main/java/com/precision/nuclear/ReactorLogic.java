package com.precision.nuclear;

/** Thermal accounting in normal coolant units. Super coolant carries twice the energy. */
final class ReactorLogic {
    static final int LIFE = 120_000 * 10;
    static final int[] POWER = {8192, 131072, 524288};
    static final int[] SLOTS = {1, 9, 25};
    static final int WARMUP = 1200;
    // Four cells at ten insertion steps, with two extra bits for lower-tier fuel.
    private static final int FULL_SLOT = 4 * 10 * 4;
    private static final int EU_PER_COOLANT = SteamBalance.EXPANSION / 2;
    private final int tier;
    private final long denominator;
    int heat;
    long remainder;
    int load;
    boolean fast;
    String trip = "";

    ReactorLogic(int tier) {
        this.tier = tier;
        denominator = (long) SLOTS[tier] * FULL_SLOT * WARMUP * EU_PER_COOLANT;
    }

    int contribution(int fuel, int cells, int level) {
        if (fuel > tier) return -1;
        return cells * level * 4 >> (tier - fuel);
    }

    int wear(int level) { return level * (fast ? 2 : 1); }
    double fraction() { return load / ((double) FULL_SLOT * SLOTS[tier]); }
    private long budget() { return remainder + (long) POWER[tier] * load * heat; }
    int flow() { return (int) (budget() / denominator); }

    void advance() {
        remainder = budget() % denominator;
        if (heat < WARMUP) heat++;
    }

    void cool() { if (heat > 0) heat--; }
    void reset() { trip = ""; }
}
