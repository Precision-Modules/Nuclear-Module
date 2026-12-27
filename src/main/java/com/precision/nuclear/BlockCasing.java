package com.precision.nuclear;

import gregtech.api.block.VariantBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.util.IStringSerializable;

public class BlockCasing extends VariantBlock<BlockCasing.Casings> {

    public BlockCasing() {
        super(Material.IRON);
        setTranslationKey("nuclear_module.casing");
        setHardness(5.0f);
        setResistance(5.0f);
        setSoundType(SoundType.METAL);
        setDefaultState(getState(Casings.REACTOR));
    }

    public enum Casings implements IStringSerializable {
        REACTOR("reactor"),
        ADVANCED_TURBINE("advanced_turbine");

        private final String name;

        Casings(String name){
            this.name = name;
        }

        @Override
        public String getName() {
            return this.name;
        }
    }
}
