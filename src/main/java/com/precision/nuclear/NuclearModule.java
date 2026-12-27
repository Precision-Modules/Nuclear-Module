package com.precision.nuclear;

import com.precision.nuclear.api.textures.NuclearTextures;
import com.precision.nuclear.common.blocks.NuclearBlocks;
import com.precision.nuclear.common.fluids.NuclearFluids;
import com.precision.nuclear.common.items.NuclearItems;
import com.precision.nuclear.common.metatileentities.NuclearMetaTileEntities;
import com.precision.nuclear.loaders.recipes.NuclearRecipeLoader;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(
        modid = NuclearModule.MODID,
        name = NuclearModule.NAME,
        version = NuclearModule.VERSION,
        dependencies =
                "required-after:gregtech@[2.8.10-beta,);required-after:mixinbooter@[10.2,);after:jei")
public final class NuclearModule {
    public static final String MODID = "nuclear-module";
    public static final String NAME = "Precision: Modules — Nuclear";
    public static final String VERSION = "1.0.0";

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }

    @Mod.EventHandler
    public void construct(FMLConstructionEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        NuclearFluids.init();
        if (event.getSide().isClient()) NuclearTextures.init();
        NuclearMetaTileEntities.init();
    }

    @SubscribeEvent
    public void registerBlocks(RegistryEvent.Register<Block> event) {
        NuclearBlocks.register(event.getRegistry());
    }

    @SubscribeEvent
    public void registerItems(RegistryEvent.Register<Item> event) {
        NuclearBlocks.registerItems(event.getRegistry());
        NuclearItems.register(event.getRegistry());
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void registerModels(ModelRegistryEvent event) {
        NuclearBlocks.registerItemModels();
        NuclearItems.registerItemModels();
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void registerColors(ColorHandlerEvent.Item event) {
        NuclearItems.registerColors(event.getItemColors());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NuclearRecipeLoader.init();
    }
}
