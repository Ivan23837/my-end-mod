package com.example.examplemod.world;

import com.example.examplemod.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EndPortal10x10Feature extends Feature<NoneFeatureConfiguration> {

    public EndPortal10x10Feature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();

        // Генерируем рамку 10×10 (периметр)
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (Math.abs(x) == 5 || Math.abs(z) == 5) {
                    BlockPos p = origin.offset(x, 0, z);
                    level.setBlock(p, ModBlocks.END_PORTAL_FRAME_10X10.get().defaultBlockState(), 3);
                }
            }
        }
        return true;
    }
}