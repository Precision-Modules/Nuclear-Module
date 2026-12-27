package com.precision.nuclear.common.metatileentities.multiblocks;

import static com.precision.nuclear.api.capability.impl.SteamBalance.*;

import com.precision.nuclear.api.textures.NuclearTextures;
import com.precision.nuclear.common.blocks.BlockNuclearCasing.Casings;
import com.precision.nuclear.common.fluids.NuclearFluids;

import gregtech.api.capability.IEnergyContainer;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.*;
import gregtech.api.pattern.*;
import gregtech.api.unification.material.Materials;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.*;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public final class SteamTurbine extends SteamController {
    private final boolean plasma;

    public SteamTurbine(ResourceLocation id, boolean plasma) {
        super(id);
        this.plasma = plasma;
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity holder) {
        return new SteamTurbine(metaTileEntityId, plasma);
    }

    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart part) {
        return NuclearTextures.TURBINE_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected ICubeRenderer getFrontOverlay() {
        return plasma
                ? Textures.LARGE_PLASMA_TURBINE_OVERLAY
                : Textures.LARGE_STEAM_TURBINE_OVERLAY;
    }

    @Override
    protected boolean hasRotor() {
        return true;
    }

    @Override
    protected void addRates(List<ITextComponent> lines) {
        lines.add(new TextComponentTranslation("nuclear.intake", throughput));
        lines.add(new TextComponentTranslation("nuclear.power", rate));
    }

    @Override
    protected void runMachine() {
        FluidStack steam =
                new FluidStack(plasma ? NuclearFluids.PLASMA : NuclearFluids.STEAM, EXPANSION);
        int eu = EXPANSION * (plasma ? PLASMA_EU : SUPER_EU);
        IEnergyContainer dynamo = getAbilities(MultiblockAbility.OUTPUT_ENERGY).get(0);
        long power =
                Math.min(
                        dynamo.getEnergyCanBeInserted(),
                        dynamo.getOutputVoltage() * dynamo.getOutputAmperage());
        if (power < eu) {
            status =
                    dynamo.getOutputVoltage() * dynamo.getOutputAmperage() < eu
                            ? "weak_dynamo"
                            : "full";
            return;
        }
        int count = units(steam, (int) Math.min(8192, power / eu));
        if (count == 0) return;
        FluidStack water = Materials.DistilledWater.getFluid(count);
        if (outputs.fill(water, false) != count) {
            stop("blocked");
            return;
        }
        steam.amount *= count;
        inputs.drain(steam, true);
        outputs.fill(water, true);
        throughput = steam.amount;
        rate = (int) dynamo.addEnergy((long) count * eu);
    }

    @Override
    protected BlockPattern createStructurePattern() {
        FactoryBlockPattern pattern = FactoryBlockPattern.start();
        if (plasma) {
            pattern.aisle("#CCC#", "#CEC#", "#CCC#")
                    .aisle("CCCCC", "CTGTC", "CCCCC")
                    .setRepeatable(5)
                    .aisle("#CCC#", "#CSC#", "#CCC#")
                    .where('#', any());
        } else {
            pattern.aisle("CCC", "CEC", "CCC")
                    .aisle("CTC", "CGC", "CTC")
                    .setRepeatable(3)
                    .aisle("CCC", "CSC", "CCC");
        }
        return pattern.where('S', selfPredicate())
                .where('E', abilities(MultiblockAbility.OUTPUT_ENERGY))
                .where('C', shell(Casings.ADVANCED_TURBINE, plasma ? 48 : 22, 1))
                .where(
                        'G',
                        states(
                                MetaBlocks.TURBINE_CASING.getState(
                                        plasma
                                                ? BlockTurbineCasing.TurbineCasingType
                                                        .TUNGSTENSTEEL_GEARBOX
                                                : BlockTurbineCasing.TurbineCasingType
                                                        .TITANIUM_GEARBOX)))
                .where(
                        'T',
                        states(
                                MetaBlocks.TURBINE_CASING.getState(
                                        plasma
                                                ? BlockTurbineCasing.TurbineCasingType
                                                        .TUNGSTENSTEEL_TURBINE_CASING
                                                : BlockTurbineCasing.TurbineCasingType
                                                        .TITANIUM_TURBINE_CASING)))
                .build();
    }
}
