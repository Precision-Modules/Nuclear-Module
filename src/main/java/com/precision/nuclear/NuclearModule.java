package com.precision.nuclear;

import gregtech.api.block.VariantItemBlock;
import gregtech.client.renderer.texture.cube.SimpleOverlayRenderer;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.*;

@Mod(modid = NuclearModule.ID, name = "Precision Modules — Nuclear", version = "1.0.0",
        dependencies = "required-after:gregtech@[2.8.10-beta,);required-after:mixinbooter@[10.2,)")
public final class NuclearModule {
    static final String ID = "nuclear-module";
    static BlockCasing casing;
    static FuelHatch fuelHatch;
    static ProcessHatch inlet, outlet;
    static final NuclearReactor[] reactors = new NuclearReactor[3];
    static final SteamPlant[] plants = new SteamPlant[4];
    static final FuelRod[] rods = new FuelRod[9];
    @SideOnly(Side.CLIENT) static SimpleOverlayRenderer reactorTexture, turbineTexture;
    @SideOnly(Side.CLIENT) static RodHatchRenderer renderer;

    static ResourceLocation id(String path) { return new ResourceLocation(ID, path); }

    @Mod.EventHandler public void construct(FMLConstructionEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Mod.EventHandler public void preInit(FMLPreInitializationEvent event) {
        PlantFluids.init();
        if (event.getSide().isClient()) initClient();
        fuelHatch = MetaTileEntities.registerMetaTileEntity(11200, new FuelHatch(id("fuel_hatch")));
        inlet = MetaTileEntities.registerMetaTileEntity(11201, new ProcessHatch(id("process_in"), false));
        outlet = MetaTileEntities.registerMetaTileEntity(11202, new ProcessHatch(id("process_out"), true));
        for (int i = 0; i < reactors.length; i++)
            reactors[i] = MetaTileEntities.registerMetaTileEntity(11203 + i, new NuclearReactor(id("reactor" + (i + 1)), i));
        for (SteamPlant.Kind kind : SteamPlant.Kind.values())
            plants[kind.ordinal()] = MetaTileEntities.registerMetaTileEntity(11206 + kind.ordinal(),
                    new SteamPlant(id(kind.name().toLowerCase(java.util.Locale.ROOT)), kind));
    }

    @SideOnly(Side.CLIENT) private static void initClient() {
        reactorTexture = new SimpleOverlayRenderer("nuclear/casing_reactor");
        turbineTexture = new SimpleOverlayRenderer("nuclear/casing_advanced_turbine");
        renderer = new RodHatchRenderer();
        MinecraftForge.EVENT_BUS.register(renderer);
    }

    @SubscribeEvent public void blocks(RegistryEvent.Register<Block> event) {
        casing = new BlockCasing();
        casing.setRegistryName(id("casing"));
        event.getRegistry().register(casing);
    }

    @SubscribeEvent public void items(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new VariantItemBlock<>(casing).setRegistryName(id("casing")));
        String[] fuels = {"uranium", "mox", "naquadah"};
        String[] sizes = {"single", "dual", "quad"};
        for (int i = 0; i < rods.length; i++) {
            FuelRod rod = new FuelRod(i / 3, 1 << (i % 3), sizes[i % 3] + "_" + fuels[i / 3] + "_rod");
            rods[i] = rod;
            event.getRegistry().registerAll(rod, rod.spent);
        }
    }

    @SideOnly(Side.CLIENT) @SubscribeEvent public void colors(ColorHandlerEvent.Item event) {
        int[] colors = {0x69e785, 0xf45656, 0x43e6dd};
        for (FuelRod rod : rods) {
            event.getItemColors().registerItemColorHandler((stack, layer) -> colors[rod.tier], rod);
            event.getItemColors().registerItemColorHandler((stack, layer) -> 0x79797b, rod.spent);
        }
    }

    @SideOnly(Side.CLIENT) @SubscribeEvent public void models(ModelRegistryEvent event) {
        for (IBlockState state : casing.getBlockState().getValidStates())
            ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(casing), casing.getMetaFromState(state),
                    new ModelResourceLocation(casing.getRegistryName(), MetaBlocks.statePropertiesToString(state.getProperties())));
        for (FuelRod rod : rods)
            for (Item item : new Item[]{rod, rod.spent})
                ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }

    @Mod.EventHandler public void init(FMLInitializationEvent event) { Recipes.init(); }
}
