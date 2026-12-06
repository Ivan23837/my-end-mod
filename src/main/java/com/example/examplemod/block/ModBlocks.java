package com.example.examplemod.block;

import com.example.examplemod.ExampleMod;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ExampleMod.MODID);

    public static final DeferredBlock<Block> END_PORTAL_FRAME_10X10 = BLOCKS.register("end_portal_frame_10x10",
            () -> new EndPortalFrame10x10(Block.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(-1.0F, 3600000.0F)
                    .sound(SoundType.GLASS)
                    .noLootTable()
                    .lightLevel(state -> state.getValue(EndPortalFrame10x10.EYE_TYPE) > 0 ? 1 : 0)));
}