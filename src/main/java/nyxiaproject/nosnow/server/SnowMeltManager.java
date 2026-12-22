package nyxiaproject.nosnow.server;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.Tags;
import nyxiaproject.nosnow.Global;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class SnowMeltManager {
    private static final Map<Long, Long> CHUNK_COOLDOWN = new HashMap<>();
    private static final Deque<ChunkPos> CHUNK_QUEUE = new ArrayDeque<>();
    private static final Map<Long, Integer> BLOCK_TIMERS = new HashMap<>();

    private SnowMeltManager() {
    }
    private static NoSnowConfig getConfig(){
        return Global.getConfig();
    }
    public static void enqueueChunksAround(ServerLevel level, ChunkPos center, int radius, long gameTime) {

        if (!isOverworld(level) || !getConfig().enabled) return;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int cx = center.x() + dx;
                int cz = center.z() + dz;
                long key = ChunkPos.pack(cx, cz);

                Long lastScan = CHUNK_COOLDOWN.get(key);
                if (lastScan != null && (gameTime - lastScan) < getConfig().chunkCooldownTicks) {
                    continue;
                }

                if (level.getChunkSource().getChunkNow(cx, cz) == null) {
                    continue;
                }

                CHUNK_COOLDOWN.put(key, gameTime);
                CHUNK_QUEUE.offer(new ChunkPos(cx, cz));
            }
        }
    }

    public static void tickLevel(ServerLevel level) {
        NoSnowConfig config = getConfig();
        if (!isOverworld(level) || !config.enabled) return;

        long gameTime = level.getGameTime();
        cleanupCooldowns(gameTime);

        // 1. Varre um número limitado de chunks por tick para descobrir alvos no topo
        int chunksScanned = 0;
        while (chunksScanned < config.maxChunksScannedPerTick && !CHUNK_QUEUE.isEmpty()) {
            ChunkPos chunkPos = CHUNK_QUEUE.poll();
            LevelChunk chunk = level.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z());
            if (chunk == null) continue;

            scanChunkTopTargets(level, chunk);
            chunksScanned++;
        }

        // 2. Avança timers e aplica substituições com orçamento por tick
        int changesApplied = 0;
        Iterator<Map.Entry<Long,Integer>> it = BLOCK_TIMERS.entrySet().iterator();

        while (it.hasNext() && changesApplied < config.maxBlockChangesPerTick) {
            Map.Entry<Long, Integer> entry = it.next();
            BlockPos pos = BlockPos.of(entry.getKey());

            if (!level.isLoaded(pos)) {
                it.remove();
                continue;
            }

            BlockState state = level.getBlockState(pos);
            //Global.info("snow: " + state.is(Blocks.SNOW));

            if (!isTargetBlock(state) || !isWarmEnough(level, pos)) {
                it.remove();
                continue;
            }

            int remaining = entry.getValue() - 1;
            if (remaining > 0) {
                entry.setValue(remaining);
                continue;
            }

            if (applyStep(level, pos, state)) {
                changesApplied++;
            }

            BlockState updated = level.getBlockState(pos);
            if (isTargetBlock(updated)) {
                entry.setValue(nextMeltDelay(level));
            } else {
                it.remove();
            }
        }
    }

    private static void scanChunkTopTargets(ServerLevel level, LevelChunk chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int x = minX + localX;
                int z = minZ + localZ;
                int topY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, localX, localZ);

                for (int y = topY; y >= level.getMinY(); y--) {
                    pos.set(x, y, z);
                    BlockState state = chunk.getBlockState(pos);
                    if (state.isAir() || getConfig().hasBlockIgnore(state)) continue;

                    if (isTargetBlock(state) && isWarmEnough(level, pos)) {
                        //Global.info("alvo encontrado em " + pos + " -> " + state);
                        BLOCK_TIMERS.putIfAbsent(pos.asLong(), nextMeltDelay(level));
                    }
                    // Ignora tudo abaixo do primeiro bloco não-ar da coluna
                    break;
                }
            }
        }
    }
    private static int nextMeltDelay(ServerLevel level) {
        NoSnowConfig config = getConfig();
        int min = Math.max(1, config.minMeltDelayTicks);
        int max = Math.max(min, config.maxMeltDelayTicks);
        if (min == max) return min;
        return min + level.getRandom().nextInt(max - min + 1);
    }
    private static boolean applyStep(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.is(Blocks.ICE)) {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_NEIGHBORS);
            return true;
        }

        if (state.is(Blocks.SNOW) && state.hasProperty(SnowLayerBlock.LAYERS)) {
            int layers = state.getValue(SnowLayerBlock.LAYERS);
            if (layers > 1) {
                BlockState next = state.setValue(SnowLayerBlock.LAYERS, layers - 1);
                level.setBlock(pos, next, Block.UPDATE_CLIENTS | Block.UPDATE_NEIGHBORS);
            } else {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_NEIGHBORS);
                // Remove o visual nevado da grama/podzol/micélio logo abaixo
                BlockPos belowPos = pos.below();
                BlockState belowState = level.getBlockState(belowPos);
                if (belowState.hasProperty(BlockStateProperties.SNOWY) && belowState.getValue(BlockStateProperties.SNOWY)) {
                    level.setBlock(belowPos, belowState.setValue(BlockStateProperties.SNOWY, false), Block.UPDATE_ALL);
                }
            }
            return true;
        }
        if (state.is(Blocks.SNOW_BLOCK)) {
            level.setBlock(pos, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS,8), Block.UPDATE_ALL);
            return true;
        }
        return false;
    }

    private static boolean isTargetBlock(BlockState state) {
        return state.is(Blocks.ICE) || state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK);
    }

    private static boolean isWarmEnough(ServerLevel level, BlockPos pos) {
        float temp = level.getBiome(pos).value().getBaseTemperature();
        return temp > getConfig().minTemperature;
    }

    private static boolean isOverworld(ServerLevel level) {
        ResourceKey<Level> dim = level.dimension();
        return Level.OVERWORLD.equals(dim);
    }

    private static void cleanupCooldowns(long gameTime) {
        if (gameTime % 200 != 0) return;
        CHUNK_COOLDOWN.entrySet().removeIf(e -> (gameTime - e.getValue()) > getConfig().chunkCooldownTicks * 4L);
    }
}