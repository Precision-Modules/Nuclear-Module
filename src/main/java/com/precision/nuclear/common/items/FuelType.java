package com.precision.nuclear.common.items;

public enum FuelType {
    URANIUM("uranium", 0, 0x69e785),
    MOX("mox", 1, 0xf45656),
    NAQUADAH("naquadah", 2, 0x43e6dd);

    public final String id;
    public final int tier;
    public final int color;

    FuelType(String id, int tier, int color) {
        this.id = id;
        this.tier = tier;
        this.color = color;
    }
}
