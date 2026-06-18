package com.magsnake.determinore.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

public class MinedMarkerStore {
    private static final Gson GSON = new GsonBuilder().create();
    private static Set<Long> minedPositions = new HashSet<>();
    private static File currentFile;

    public static void loadForCurrentWorld() {
        minedPositions.clear();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getServer() == null) return; // Only works with integrated server for now or known seeds
        
        long seed;
        try {
            seed = client.getServer().getOverworld().getSeed();
        } catch (Exception e) {
            return;
        }

        File dir = new File(FabricLoader.getInstance().getConfigDir().toFile(), "determinore_data");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        currentFile = new File(dir, "mined_" + seed + ".json");
        if (currentFile.exists()) {
            try (FileReader reader = new FileReader(currentFile)) {
                Type type = new TypeToken<Set<Long>>(){}.getType();
                Set<Long> data = GSON.fromJson(reader, type);
                if (data != null) {
                    minedPositions = data;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void save() {
        if (currentFile == null) return;
        try (FileWriter writer = new FileWriter(currentFile)) {
            GSON.toJson(minedPositions, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean isMined(BlockPos pos) {
        return minedPositions.contains(pos.asLong());
    }

    public static void markMined(BlockPos pos) {
        if (minedPositions.add(pos.asLong())) {
            // Optional: save periodically instead of every block to save I/O
            save();
        }
    }
}
