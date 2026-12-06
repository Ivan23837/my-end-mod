package com.example.examplemod.block;

import com.example.examplemod.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class EndPortalFrame10x10 extends HorizontalDirectionalBlock {
    public static final MapCodec<EndPortalFrame10x10> CODEC = simpleCodec(EndPortalFrame10x10::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty HAS_EYE = BooleanProperty.create("has_eye");
    public static final IntegerProperty EYE_TYPE = IntegerProperty.create("eye_type", 0, 40);

    public EndPortalFrame10x10(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HAS_EYE, false).setValue(EYE_TYPE, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HAS_EYE, EYE_TYPE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && !state.getValue(HAS_EYE)) {
            int eyeIndex = -1;
            for (int i = 0; i < ModItems.CUSTOM_EYES.size(); i++) {
                if (stack.is(ModItems.CUSTOM_EYES.get(i).get())) {
                    eyeIndex = i + 1;
                    break;
                }
            }

            if (eyeIndex != -1) {
                // Проверяем на дубликаты
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-12, -2, -12), pos.offset(12, 2, 12))) {
                    BlockState s = level.getBlockState(p);
                    if (s.is(this) && s.getValue(EYE_TYPE) == eyeIndex) {
                        level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0F, 0.5F);
                        return ItemInteractionResult.FAIL;
                    }
                }

                // Ставим глаз
                level.setBlock(pos, state.setValue(HAS_EYE, true).setValue(EYE_TYPE, eyeIndex), 3);
                if (!player.isCreative()) stack.shrink(1);
                checkPortal(level, pos);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private void checkPortal(Level level, BlockPos pos) {
        int count = 0;
        int minX = pos.getX(), maxX = pos.getX();
        int minZ = pos.getZ(), maxZ = pos.getZ();
        int y = pos.getY();

        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-12, -2, -12), pos.offset(12, 2, 12))) {
            BlockState s = level.getBlockState(p);
            if (s.is(this) && s.getValue(HAS_EYE)) {
                count++;
                minX = Math.min(minX, p.getX());
                maxX = Math.max(maxX, p.getX());
                minZ = Math.min(minZ, p.getZ());
                maxZ = Math.max(maxZ, p.getZ());
            }
        }

        if (count >= 40) {
            int centerX = minX + (maxX - minX) / 2;
            int centerZ = minZ + (maxZ - minZ) / 2;
            fillPortalInterior(level, new BlockPos(centerX, y, centerZ));
        }
    }

    private void fillPortalInterior(Level level, BlockPos center) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                BlockPos p = center.offset(x, 0, z);
                if (level.getBlockState(p).isAir()) {
                    level.setBlock(p, Blocks.END_PORTAL.defaultBlockState(), 3);
                }
            }
        }
    }
}