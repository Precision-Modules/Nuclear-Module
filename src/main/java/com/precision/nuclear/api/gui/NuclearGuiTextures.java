package com.precision.nuclear.api.gui;

import com.precision.nuclear.NuclearModule;

import gregtech.api.gui.resources.TextureArea;

public final class NuclearGuiTextures {
    private NuclearGuiTextures() {}

    private static TextureArea image(String path) {
        return new TextureArea(NuclearModule.id(path), 0, 0, 1, 1);
    }

    public static final TextureArea ROD_HATCH_BACKGROUND =
            image("textures/gui/rod_hatch_background.png");
    public static final TextureArea NUCLEAR_REACTOR_BACKGROUND =
            image("textures/gui/nuclear_reactor_background.png");

    public static final TextureArea ROD_UP_BUTTON = image("textures/gui/rod_up_button.png");
    public static final TextureArea ROD_DOWN_BUTTON = image("textures/gui/rod_down_button.png");
    public static final TextureArea REACTOR_ROD_UP_BUTTON =
            image("textures/gui/reactor_rod_up_button.png");
    public static final TextureArea REACTOR_ROD_DOWN_BUTTON =
            image("textures/gui/reactor_rod_down_button.png");
    public static final TextureArea TURN_BUTTON = image("textures/gui/turn_button.png");

    public static final TextureArea ROD_SLOT = image("textures/gui/slot_rod.png");

    public static final TextureArea ROD_LEVEL = image("textures/gui/rod_level.png");
    public static final TextureArea REACTOR_HEAT_BAR = image("textures/gui/reactor_heat_bar.png");
}
