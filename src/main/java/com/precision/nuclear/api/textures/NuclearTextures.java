package com.precision.nuclear.api.textures;

import com.precision.nuclear.NuclearModule;

import gregtech.client.renderer.texture.cube.SimpleOverlayRenderer;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class NuclearTextures {
    private NuclearTextures() {}

    public static final SimpleOverlayRenderer REACTOR_CASING =
            new SimpleOverlayRenderer(NuclearModule.MODID + ":nuclear/casing_reactor");
    public static final SimpleOverlayRenderer TURBINE_CASING =
            new SimpleOverlayRenderer(NuclearModule.MODID + ":nuclear/casing_advanced_turbine");
    public static final RodHatchRenderer ROD_HATCH = new RodHatchRenderer();

    public static void init() {
        MinecraftForge.EVENT_BUS.register(ROD_HATCH);
    }
}
