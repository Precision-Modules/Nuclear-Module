package com.precision.nuclear.api.textures;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.ColourMultiplier;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Cuboid6;
import codechicken.lib.vec.Matrix4;

import com.precision.nuclear.NuclearModule;

import gregtech.api.util.GTUtility;
import gregtech.client.renderer.cclop.LightMapOperation;
import gregtech.client.renderer.texture.Textures;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.apache.commons.lang3.ArrayUtils;

@SideOnly(Side.CLIENT)
public final class RodHatchRenderer {

    private TextureAtlasSprite rodHatchBaseTexture;
    private TextureAtlasSprite quadRodTexture;
    private TextureAtlasSprite dualRodTexture;
    private TextureAtlasSprite rodTexture;

    @SubscribeEvent
    public void registerIcons(TextureStitchEvent.Pre event) {
        TextureMap textureMap = event.getMap();
        rodHatchBaseTexture =
                textureMap.registerSprite(NuclearModule.id("blocks/nuclear/base_rod_hatch"));
        quadRodTexture = textureMap.registerSprite(NuclearModule.id("blocks/nuclear/quad_rod"));
        dualRodTexture = textureMap.registerSprite(NuclearModule.id("blocks/nuclear/dual_rod"));
        rodTexture = textureMap.registerSprite(NuclearModule.id("blocks/nuclear/rod"));
    }

    public void renderSided(
            CCRenderState renderState,
            Matrix4 translation,
            IVertexOperation[] pipeline,
            int rodAmount,
            int tint) {
        Textures.renderFace(
                renderState,
                translation,
                (IVertexOperation[])
                        ArrayUtils.addAll(
                                pipeline, new IVertexOperation[] {new LightMapOperation(240, 240)}),
                EnumFacing.UP,
                Cuboid6.full,
                this.rodHatchBaseTexture,
                BlockRenderLayer.CUTOUT_MIPPED);
        if (rodAmount > 0) {
            TextureAtlasSprite sprite =
                    rodAmount == 4 ? quadRodTexture : rodAmount == 2 ? dualRodTexture : rodTexture;
            IVertexOperation[] color =
                    (IVertexOperation[])
                            ArrayUtils.add(
                                    pipeline,
                                    new ColourMultiplier(
                                            GTUtility.convertRGBtoOpaqueRGBA_CL(tint)));
            Textures.renderFace(
                    renderState,
                    translation,
                    color,
                    EnumFacing.UP,
                    Cuboid6.full,
                    sprite,
                    BlockRenderLayer.CUTOUT_MIPPED);
        }
    }
}
