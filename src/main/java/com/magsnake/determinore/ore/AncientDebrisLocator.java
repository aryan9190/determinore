package com.magsnake.determinore.ore;

import com.magsnake.determinore.data.MinedMarkerStore;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.ChunkRandom;
import net.minecraft.util.math.random.Xoroshiro128PlusPlusRandom;

import java.util.ArrayList;
import java.util.List;

public class AncientDebrisLocator {
    
    public static List<OreMarker> calculateChunk(long currentSeed, ChunkPos pos, ChunkRandom random) {
        List<OreMarker> markers = new ArrayList<>();
        
        long populationSeed = random.setPopulationSeed(currentSeed, pos.getStartX(), pos.getStartZ());
        
        // Use a deterministic feature index for debris
        int featureIndex = Math.abs(OreType.ANCIENT_DEBRIS.getId().hashCode()) % 100;
        random.setDecoratorSeed(populationSeed, featureIndex, 6); // UNDERGROUND_DECORATION

        // Small blob 1 (Y: 8 to 22, peak at 15) -> Triangle distribution
        int y1 = random.nextInt(15 - 8) + random.nextInt(22 - 15) + 8; // approximation
        int x1 = pos.getStartX() + random.nextInt(16);
        int z1 = pos.getStartZ() + random.nextInt(16);
        generateDebrisBlob(x1, y1, z1, 3, random, markers);

        // Small blob 2 (Y: 8 to 119) -> Uniform distribution
        int y2 = random.nextInt(119 - 8) + 8;
        int x2 = pos.getStartX() + random.nextInt(16);
        int z2 = pos.getStartZ() + random.nextInt(16);
        generateDebrisBlob(x2, y2, z2, 2, random, markers);

        return markers;
    }

    private static void generateDebrisBlob(int x, int y, int z, int size, ChunkRandom random, List<OreMarker> markers) {
        // Debris uses standard ore feature logic but with very small sizes
        float f = random.nextFloat() * (float)Math.PI;
        float g = (float)size / 8.0F;
        int i = (int) Math.ceil(((float)size / 16.0F * 2.0F + 1.0F) / 2.0F);
        
        // Simplified small blob generation for debris
        for (int dx = -i; dx <= i; dx++) {
            for (int dy = -i; dy <= i; dy++) {
                for (int dz = -i; dz <= i; dz++) {
                    if (random.nextFloat() < 0.5f) { // Debris generates sparsely
                        BlockPos pos = new BlockPos(x + dx, y + dy, z + dz);
                        if (!MinedMarkerStore.isMined(pos)) {
                            markers.add(new OreMarker(pos, OreType.ANCIENT_DEBRIS));
                        }
                    }
                }
            }
        }
    }
}
