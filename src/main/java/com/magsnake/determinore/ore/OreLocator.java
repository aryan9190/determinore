package com.magsnake.determinore.ore;

import com.magsnake.determinore.config.DeterminOreConfig;
import com.magsnake.determinore.data.MinedMarkerStore;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.ChunkRandom;
import net.minecraft.util.math.random.Xoroshiro128PlusPlusRandom;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.World;

public class OreLocator {
    // Cache for chunks within render distance
    public static final Map<ChunkPos, List<OreMarker>> chunkCache = new ConcurrentHashMap<>();

    private static long currentSeed = 0;
    private static boolean seedKnown = false;

    public static void clearCache() {
        chunkCache.clear();
        updateSeed();
    }

    public static void updateSeed() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getServer() != null && client.getServer().getOverworld() != null) {
            currentSeed = client.getServer().getOverworld().getSeed();
            seedKnown = true;
        } else {
            // In a real mod we might have a manual command to set the seed if playing on a server
            seedKnown = false;
        }
    }

    public static void reload(ChunkPos centerChunk) {
        clearCache();
        if (!seedKnown) return;
        
        int renderDistance = MinecraftClient.getInstance().options.getViewDistance().getValue();
        for (int x = -renderDistance; x <= renderDistance; x++) {
            for (int z = -renderDistance; z <= renderDistance; z++) {
                ChunkPos pos = new ChunkPos(centerChunk.x + x, centerChunk.z + z);
                calculateChunk(pos);
            }
        }
    }

    public static void ensureChunkCalculated(ChunkPos pos) {
        if (!seedKnown) {
            updateSeed();
            if (!seedKnown) return;
        }
        if (!chunkCache.containsKey(pos)) {
            calculateChunk(pos);
        }
    }

    private static void calculateChunk(ChunkPos pos) {
        List<OreMarker> markers = new ArrayList<>();
        
        // This is a simplified determinism logic for ore generation.
        // We initialize the chunk random using vanilla's logic for the UNDERGROUND_DECORATION step.
        ChunkRandom random = new ChunkRandom(new Xoroshiro128PlusPlusRandom(0));
        
        for (String activeOre : DeterminOreConfig.activeOres) {
            OreType type = OreType.fromId(activeOre);
            if (type == null) continue;

            if (type == OreType.ANCIENT_DEBRIS) {
                markers.addAll(AncientDebrisLocator.calculateChunk(currentSeed, pos, random));
                continue;
            }

            // Standard Ores
            long populationSeed = random.setPopulationSeed(currentSeed, pos.getStartX(), pos.getStartZ());
            
            // Feature index typically depends on the biome, but for a standalone calculator we use fixed characteristic offsets
            // Or we just seed directly based on ore name hash to get a deterministic per-ore seed
            int featureIndex = Math.abs(type.getId().hashCode()) % 100;
            random.setDecoratorSeed(populationSeed, featureIndex, 6); // 6 is UNDERGROUND_DECORATION

            int count = getVeinCount(type);
            for (int i = 0; i < count; i++) {
                int y = getYLevel(type, random);
                if (y == Integer.MIN_VALUE) continue;
                
                int x = pos.getStartX() + random.nextInt(16);
                int z = pos.getStartZ() + random.nextInt(16);
                
                int size = getVeinSize(type);
                generateVein(x, y, z, size, random, type, markers);
            }
        }
        
        chunkCache.put(pos, markers);
    }

    private static void generateVein(int x, int y, int z, int size, ChunkRandom random, OreType type, List<OreMarker> markers) {
        float f = random.nextFloat() * (float)Math.PI;
        float g = (float)size / 8.0F;
        int i = MathHelper.ceil(((float)size / 16.0F * 2.0F + 1.0F) / 2.0F);
        double d = (double)x + Math.sin(f) * (double)g;
        double e = (double)x - Math.sin(f) * (double)g;
        double h = (double)z + Math.cos(f) * (double)g;
        double j = (double)z - Math.cos(f) * (double)g;
        double l = (double)(y + random.nextInt(3) - 2);
        double m = (double)(y + random.nextInt(3) - 2);

        for (int n = 0; n < size; ++n) {
            float o = (float)n / (float)size;
            double p = MathHelper.lerp((double)o, d, e);
            double q = MathHelper.lerp((double)o, l, m);
            double r = MathHelper.lerp((double)o, h, j);
            double s = random.nextDouble() * (double)size / 16.0D;
            double t = ((double)(MathHelper.sin((float)Math.PI * o) + 1.0F) * s + 1.0D) / 2.0D;
            int u = MathHelper.floor(p - t);
            int v = MathHelper.floor(p + t);
            int w = MathHelper.floor(q - t);
            int aa = MathHelper.floor(q + t);
            int ab = MathHelper.floor(r - t);
            int ac = MathHelper.floor(r + t);

            for (int ad = u; ad <= v; ++ad) {
                double ae = ((double)ad + 0.5D - p) / t;
                if (ae * ae < 1.0D) {
                    for (int af = w; af <= aa; ++af) {
                        double ag = ((double)af + 0.5D - q) / t;
                        if (ae * ae + ag * ag < 1.0D) {
                            for (int ah = ab; ah <= ac; ++ah) {
                                double ai = ((double)ah + 0.5D - r) / t;
                                if (ae * ae + ag * ag + ai * ai < 1.0D) {
                                    BlockPos pos = new BlockPos(ad, af, ah);
                                    if (!MinedMarkerStore.isMined(pos)) {
                                        markers.add(new OreMarker(pos, type));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static int getVeinCount(OreType type) {
        switch (type) {
            case DIAMOND: return 7;
            case COAL: return 30;
            case IRON: return 14;
            case COPPER: return 16;
            case GOLD: return 4;
            case REDSTONE: return 8;
            case EMERALD: return 50; // Emeralds try 50 times but only place 1 block per try
            case LAPIS: return 2;
            default: return 1;
        }
    }

    private static int getVeinSize(OreType type) {
        switch (type) {
            case DIAMOND: return 4; // average size
            case COAL: return 17;
            case IRON: return 9;
            case COPPER: return 10;
            case GOLD: return 9;
            case REDSTONE: return 8;
            case EMERALD: return 3;
            case LAPIS: return 7;
            default: return 5;
        }
    }

    private static int getYLevel(OreType type, ChunkRandom random) {
        // Approximate Y level distributions based on 1.18+ generation
        switch (type) {
            case DIAMOND:
                // Triangle distribution between -64 and 16
                return random.nextInt(16 - (-64)) + random.nextInt(16 - (-64)) - 64;
            case COAL:
                return random.nextInt(192) + 0;
            case IRON:
                return random.nextInt(80) - 16;
            case COPPER:
                return random.nextInt(112) - 16;
            case GOLD:
                return random.nextInt(64) - 32;
            case REDSTONE:
                return random.nextInt(15 - (-64)) + random.nextInt(15 - (-64)) - 64;
            case EMERALD:
                return random.nextInt(200) + random.nextInt(200) - 16;
            case LAPIS:
                return random.nextInt(32) + random.nextInt(32) - 64;
            default:
                return Integer.MIN_VALUE;
        }
    }

    public static void pruneMinedBlocks(World world) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        ChunkPos current = client.player.getChunkPos();
        int renderDistance = client.options.getViewDistance().getValue();
        
        for (int x = -renderDistance; x <= renderDistance; x++) {
            for (int z = -renderDistance; z <= renderDistance; z++) {
                ChunkPos pos = new ChunkPos(current.x + x, current.z + z);
                List<OreMarker> markers = chunkCache.get(pos);
                if (markers != null) {
                    markers.removeIf(marker -> {
                        if (world.isChunkLoaded(marker.pos)) {
                            // Verify block state
                            if (world.getBlockState(marker.pos).isAir()) { // simplified
                                MinedMarkerStore.markMined(marker.pos);
                                return true;
                            }
                        }
                        return false;
                    });
                }
            }
        }
    }
}
