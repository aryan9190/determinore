package com.magsnake.determinore.render;

import com.magsnake.determinore.ore.OreLocator;
import com.magsnake.determinore.ore.OreMarker;
import com.magsnake.determinore.ore.OreType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import java.util.List;

public class OreMarkerRenderer {
    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        Camera camera = context.camera();
        Vec3d cameraPos = camera.getPos();
        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider.Immediate consumers = client.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer vertexConsumer = consumers.getBuffer(RenderLayer.getLines());

        int renderDistance = client.options.getViewDistance().getValue();
        ChunkPos center = client.player.getChunkPos();

        RenderSystem.disableDepthTest();
        RenderSystem.lineWidth(2.0f);

        for (int x = -renderDistance; x <= renderDistance; x++) {
            for (int z = -renderDistance; z <= renderDistance; z++) {
                ChunkPos pos = new ChunkPos(center.x + x, center.z + z);
                OreLocator.ensureChunkCalculated(pos);
                
                List<OreMarker> markers = OreLocator.chunkCache.get(pos);
                if (markers != null) {
                    for (OreMarker marker : markers) {
                        // Dimension check
                        if (!client.world.getDimensionEntry().getKey().get().getValue().toString().equals(marker.type.getDimension())) {
                            continue;
                        }

                        drawBox(matrices, vertexConsumer, marker, cameraPos);
                    }
                }
            }
        }

        consumers.draw();
        RenderSystem.enableDepthTest();
    }

    private static void drawBox(MatrixStack matrices, VertexConsumer vertexConsumer, OreMarker marker, Vec3d cameraPos) {
        BlockPos pos = marker.pos;
        int color = marker.type.getColor();
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;
        float a = 0.8f;

        if (marker.type == OreType.ANCIENT_DEBRIS) {
            // Pulse effect for ancient debris
            long time = System.currentTimeMillis();
            a = 0.5f + 0.5f * (float) Math.sin(time / 200.0);
        }

        double minX = pos.getX() - cameraPos.x;
        double minY = pos.getY() - cameraPos.y;
        double minZ = pos.getZ() - cameraPos.z;
        double maxX = minX + 1.0;
        double maxY = minY + 1.0;
        double maxZ = minZ + 1.0;

        // Bounding box edges
        drawLine(matrices, vertexConsumer, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        drawLine(matrices, vertexConsumer, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        drawLine(matrices, vertexConsumer, minX, minY, minZ, minX, minY, maxZ, r, g, b, a);

        drawLine(matrices, vertexConsumer, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        drawLine(matrices, vertexConsumer, maxX, maxY, maxZ, maxX, minY, maxZ, r, g, b, a);
        drawLine(matrices, vertexConsumer, maxX, maxY, maxZ, maxX, maxY, minZ, r, g, b, a);

        drawLine(matrices, vertexConsumer, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        drawLine(matrices, vertexConsumer, minX, maxY, minZ, minX, maxY, maxZ, r, g, b, a);

        drawLine(matrices, vertexConsumer, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        drawLine(matrices, vertexConsumer, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);

        drawLine(matrices, vertexConsumer, minX, minY, maxZ, maxX, minY, maxZ, r, g, b, a);
        drawLine(matrices, vertexConsumer, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
    }

    private static void drawLine(MatrixStack matrices, VertexConsumer vertexConsumer, double x1, double y1, double z1, double x2, double y2, double z2, float r, float g, float b, float a) {
        MatrixStack.Entry entry = matrices.peek();
        vertexConsumer.vertex(entry, (float) x1, (float) y1, (float) z1).color(r, g, b, a).normal(entry, 0, 1, 0);
        vertexConsumer.vertex(entry, (float) x2, (float) y2, (float) z2).color(r, g, b, a).normal(entry, 0, 1, 0);
    }
}
