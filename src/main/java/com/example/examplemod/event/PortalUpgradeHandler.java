package com.example.examplemod.event;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.block.EndPortalFrame10x10;
import com.example.examplemod.block.ModBlocks;
import com.example.examplemod.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = ExampleMod.MODID)
public class PortalUpgradeHandler {

    private static final List<UpgradeTask> ACTIVE_TASKS = new ArrayList<>();

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = event.getItemStack();

        if (state.is(Blocks.END_PORTAL_FRAME) && !state.getValue(net.minecraft.world.level.block.EndPortalFrameBlock.HAS_EYE)) {
            boolean isCustomEye = ModItems.CUSTOM_EYES.stream().anyMatch(eye -> stack.is(eye.get()));

            if (isCustomEye && level instanceof ServerLevel serverLevel) {
                BlockPos center = findPortalCenter(level, pos);
                
                if (center != null) {
                    boolean isAlreadyUpgrading = ACTIVE_TASKS.stream().anyMatch(t -> t.center.equals(center));
                    
                    if (!isAlreadyUpgrading) {
                        event.setCanceled(true);
                        event.setCancellationResult(InteractionResult.SUCCESS);

                        ACTIVE_TASKS.add(new UpgradeTask(serverLevel, center));
                        if (!event.getEntity().isCreative()) {
                            stack.shrink(1);
                        }
                    } else {
                        event.setCanceled(true);
                        event.setCancellationResult(InteractionResult.FAIL);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        Iterator<UpgradeTask> iterator = ACTIVE_TASKS.iterator();
        while (iterator.hasNext()) {
            UpgradeTask task = iterator.next();
            if (task.tick()) {
                iterator.remove();
            }
        }
    }

    private static BlockPos findPortalCenter(Level level, BlockPos pos) {
        int minX = pos.getX(), maxX = pos.getX();
        int minZ = pos.getZ(), maxZ = pos.getZ();
        int y = pos.getY();

        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                BlockPos p = pos.offset(x, 0, z);
                if (level.getBlockState(p).is(Blocks.END_PORTAL_FRAME)) {
                    minX = Math.min(minX, p.getX());
                    maxX = Math.max(maxX, p.getX());
                    minZ = Math.min(minZ, p.getZ());
                    maxZ = Math.max(maxZ, p.getZ());
                }
            }
        }
        
        if (maxX > minX && maxZ > minZ) {
            return new BlockPos((minX + maxX) / 2, y, (minZ + maxZ) / 2);
        }
        return null;
    }

    private static class UpgradeTask {
        private final ServerLevel level;
        private final BlockPos center;
        private int ticks = 0;

        public UpgradeTask(ServerLevel level, BlockPos center) {
            this.level = level;
            this.center = center;
        }

        public boolean tick() {
            ticks++;

            // 1. Звук и первые частицы (В момент клика)
            if (ticks == 1) {
                level.playSound(null, center, SoundEvents.ENDER_EYE_LAUNCH, SoundSource.BLOCKS, 1.0F, 0.5F);
                spawnRingParticles(level, center, 3, ParticleTypes.PORTAL);
            }
            
            // 2. Разрушение старого портала (через 1 секунду)
            if (ticks == 20) {
                pushPlayersAway(level, center);
                destroyVanillaFrame(level, center);
                level.playSound(null, center, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.5F, 0.5F);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.getX(), center.getY(), center.getZ(), 5, 2, 0, 2, 0);
                spawnRingParticles(level, center, 5, ParticleTypes.REVERSE_PORTAL);
            }

            // 3. Появление новой коробки с лавой (через 2 секунды)
            if (ticks == 40) {
                pushPlayersAway(level, center);
                buildLavaBox(level, center);
                level.playSound(null, center, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.playSound(null, center, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0F, 0.8F);
                spawnRingParticles(level, center, 5, ParticleTypes.DRAGON_BREATH);
            }

            // 4. НОВОЕ: Затяжные эффекты Энда (с 40 по 140 тик = 5 секунд после постройки)
            if (ticks >= 40 && ticks <= 140) {
                // Каждые 2 тика: искры END_ROD поднимаются из лавы
                if (ticks % 2 == 0) {
                    for (int i = 0; i < 3; i++) {
                        double x = center.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 8;
                        double y = center.getY() - 4 + level.random.nextDouble() * 3;
                        double z = center.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 8;
                        level.sendParticles(ParticleTypes.END_ROD, x, y, z, 1, 0, 0.1, 0, 0.05);
                    }
                }
                
                // Каждые 3 тика: фиолетовые частицы портала кружат по периметру рамки
                if (ticks % 3 == 0) {
                    for (int i = 0; i < 4; i++) {
                        double angle = level.random.nextDouble() * Math.PI * 2;
                        double radius = 5.5; // Чуть больше рамки
                        double x = center.getX() + 0.5 + Math.cos(angle) * radius;
                        double y = center.getY() + level.random.nextDouble() * 2;
                        double z = center.getZ() + 0.5 + Math.sin(angle) * radius;
                        level.sendParticles(ParticleTypes.PORTAL, x, y, z, 1, 0, 0.2, 0, 0.1);
                    }
                }
                
                // Каждые 5 тиков: Дыхание дракона медленно рассеивается над центром
                if (ticks % 5 == 0) {
                    level.sendParticles(ParticleTypes.DRAGON_BREATH, center.getX() + 0.5, center.getY() - 1, center.getZ() + 0.5, 10, 4, 1, 4, 0.02);
                }
            }

            // Анимация завершается только на 140-м тике (7 секунд от начала)
            return ticks >= 140;
        }

        private void pushPlayersAway(ServerLevel level, BlockPos center) {
            AABB area = new AABB(center).inflate(15);
            List<Player> players = level.getEntitiesOfClass(Player.class, area);
            for (Player player : players) {
                double dx = player.getX() - (center.getX() + 0.5);
                double dz = player.getZ() - (center.getZ() + 0.5);
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist < 12) {
                    if (dist < 0.1) {
                        dx = 1; dz = 0; dist = 1;
                    }
                    double safeX = center.getX() + 0.5 + (dx / dist) * 14;
                    double safeZ = center.getZ() + 0.5 + (dz / dist) * 14;
                    player.teleportTo(safeX, center.getY() + 1, safeZ);
                    player.hurtMarked = true;
                }
            }
        }

        private void destroyVanillaFrame(ServerLevel level, BlockPos center) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos p = center.offset(x, 0, z);
                    if (level.getBlockState(p).is(Blocks.END_PORTAL_FRAME) || level.getBlockState(p).is(Blocks.END_PORTAL)) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }

        private void buildLavaBox(ServerLevel level, BlockPos center) {
            for (int x = -5; x <= 5; x++) {
                for (int z = -5; z <= 5; z++) {
                    
                    for (int yOffset = -1; yOffset >= -6; yOffset--) {
                        level.setBlock(center.offset(x, yOffset, z), Blocks.AIR.defaultBlockState(), 3);
                    }
                    
                    boolean isPerimeter = Math.abs(x) == 5 || Math.abs(z) == 5;
                    boolean isInside = Math.abs(x) <= 4 && Math.abs(z) <= 4;

                    level.setBlock(center.offset(x, -5, z), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);

                    for (int wallY = -4; wallY <= -1; wallY++) {
                        if (isPerimeter) {
                            level.setBlock(center.offset(x, wallY, z), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
                        } else if (isInside) {
                            if (wallY == -4) {
                                level.setBlock(center.offset(x, wallY, z), Blocks.LAVA.defaultBlockState(), 3);
                            } else {
                                level.setBlock(center.offset(x, wallY, z), Blocks.AIR.defaultBlockState(), 3);
                            }
                        }
                    }

                    if (isPerimeter) {
                        // ВЫЧИСЛЯЕМ НАПРАВЛЕНИЕ К ЦЕНТРУ
                        Direction inwardFacing = getInwardFacing(x, z);
                        level.setBlock(center.offset(x, 0, z), ModBlocks.END_PORTAL_FRAME_10X10.get().defaultBlockState().setValue(EndPortalFrame10x10.FACING, inwardFacing), 3);
                    } else {
                        level.setBlock(center.offset(x, 0, z), Blocks.AIR.defaultBlockState(), 3);
                    }

                    level.setBlock(center.offset(x, 1, z), Blocks.AIR.defaultBlockState(), 3);
                    level.setBlock(center.offset(x, 2, z), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        // Вспомогательный метод для вычисления направления внутрь
        private static Direction getInwardFacing(int x, int z) {
            if (Math.abs(x) > Math.abs(z)) {
                // Блок находится слева или справа
                return x > 0 ? Direction.WEST : Direction.EAST;
            } else if (Math.abs(z) > Math.abs(x)) {
                // Блок находится спереди или сзади
                return z > 0 ? Direction.NORTH : Direction.SOUTH;
            } else {
                // Угловые блоки (где |x| == |z| == 5). 
                // Для углов выбираем ось X (глаз будет смотреть вбок, но это лучше, чем в стену)
                return x > 0 ? Direction.WEST : Direction.EAST;
            }
        }

        private void spawnRingParticles(ServerLevel level, BlockPos center, int radius, SimpleParticleType particle) {
            for (int i = 0; i < 360; i += 15) {
                double angle = Math.toRadians(i);
                double x = center.getX() + 0.5 + Math.cos(angle) * radius;
                double z = center.getZ() + 0.5 + Math.sin(angle) * radius;
                level.sendParticles(particle, x, center.getY() + 0.5, z, 1, 0, 0.2, 0, 0.05);
            }
        }
    }
}