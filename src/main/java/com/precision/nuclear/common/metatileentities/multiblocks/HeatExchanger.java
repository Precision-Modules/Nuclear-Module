package com.precision.nuclear.common.metatileentities.multiblocks;

import static com.precision.nuclear.api.capability.impl.SteamBalance.*;

import com.precision.nuclear.api.textures.NuclearTextures;
import com.precision.nuclear.common.blocks.BlockNuclearCasing.Casings;
import com.precision.nuclear.common.fluids.NuclearFluids;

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

public final class HeatExchanger extends SteamController {
    private final boolean advanced;

    public HeatExchanger(ResourceLocation id, boolean advanced) {
        super(id);
        this.advanced = advanced;
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity holder) {
        return new HeatExchanger(metaTileEntityId, advanced);
    }

    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart part) {
        return NuclearTextures.REACTOR_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected ICubeRenderer getFrontOverlay() {
        return advanced ? Textures.FUSION_REACTOR_OVERLAY : Textures.FLUID_HEATER_OVERLAY;
    }

    @Override
    protected void addRates(List<ITextComponent> lines) {
        lines.add(
                new TextComponentTranslation(
                        advanced ? "nuclear.helium" : "nuclear.flow", throughput));
        lines.add(new TextComponentTranslation("nuclear.steam", rate));
    }

    @Override
    protected void runMachine() {
        if (advanced) {
            exchange(
                    new FluidStack(NuclearFluids.STEAM, HELIUM_BATCH),
                    Materials.Helium.getPlasma(1),
                    new FluidStack(NuclearFluids.PLASMA, HELIUM_BATCH),
                    Materials.Helium.getFluid(1),
                    64);
        } else {
            boolean fast = available(new FluidStack(NuclearFluids.HOT_SUPER, 1));
            FluidStack water = Materials.DistilledWater.getFluid(1);
            if (!available(water)) water = Materials.Water.getFluid(1);
            exchange(
                    new FluidStack(fast ? NuclearFluids.HOT_SUPER : NuclearFluids.HOT, 1),
                    water,
                    fast
                            ? new FluidStack(NuclearFluids.STEAM, EXPANSION)
                            : Materials.Steam.getFluid(EXPANSION),
                    new FluidStack(fast ? NuclearFluids.SUPER : NuclearFluids.COOLANT, 1),
                    8192);
        }
    }

    private void exchange(
            FluidStack hot, FluidStack feed, FluidStack steam, FluidStack returned, int limit) {
        int count = units(hot, limit);
        if (count == 0) return;
        count = Math.min(count, units(feed, count));
        if (count == 0) {
            if (advanced) status = "no_plasma";
            else stop("water");
            return;
        }
        // Reserve distinct tanks so two simulated fills cannot claim the same empty hatch.
        List<IFluidTank> tanks = getAbilities(MultiblockAbility.EXPORT_FLUIDS);
        IFluidTank first = null, second = null;
        int best = 0;
        steam.amount *= count;
        returned.amount *= count;
        for (IFluidTank a : tanks) {
            int capacity = a.fill(steam, false) / (steam.amount / count);
            if (capacity <= best) continue;
            for (IFluidTank b : tanks) {
                if (a == b) continue;
                int fits = Math.min(capacity, b.fill(returned, false) / (returned.amount / count));
                if (fits > best) {
                    first = a;
                    second = b;
                    best = fits;
                }
            }
        }
        if (best == 0) {
            stop("blocked");
            return;
        }
        hot.amount *= best;
        feed.amount *= best;
        steam.amount = steam.amount / count * best;
        returned.amount = returned.amount / count * best;
        inputs.drain(hot, true);
        inputs.drain(feed, true);
        first.fill(steam, true);
        second.fill(returned, true);
        throughput = returned.amount;
        rate = steam.amount;
    }

    @Override
    protected BlockPattern createStructurePattern() {
        FactoryBlockPattern pattern = FactoryBlockPattern.start();
        if (advanced) {
            pattern.aisle("#CCC#", "CCCCC", "CCCCC", "CCCCC", "#CCC#")
                    .aisle("#CCC#", "CPHPC", "CHPHC", "CPHPC", "#CCC#")
                    .setRepeatable(3)
                    .aisle("#CCC#", "CCCCC", "CCSCC", "CCCCC", "#CCC#")
                    .where(
                            'H',
                            states(
                                    MetaBlocks.METAL_CASING.getState(
                                            BlockMetalCasing.MetalCasingType.TUNGSTENSTEEL_ROBUST)))
                    .where('#', any());
        } else {
            pattern.aisle("CCC", "CCC", "CCC", "CCC", "CCC")
                    .aisle("CCC", "CPC", "CPC", "CPC", "CCC")
                    .aisle("CCC", "CSC", "CCC", "CCC", "CCC");
        }
        return pattern.where('S', selfPredicate())
                .where('C', shell(Casings.REACTOR, advanced ? 60 : 28, 2))
                .where(
                        'P',
                        states(
                                MetaBlocks.BOILER_CASING.getState(
                                        advanced
                                                ? BlockBoilerCasing.BoilerCasingType
                                                        .TUNGSTENSTEEL_PIPE
                                                : BlockBoilerCasing.BoilerCasingType
                                                        .TITANIUM_PIPE)))
                .build();
    }
}
