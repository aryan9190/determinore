package com.magsnake.determinore;

import com.magsnake.determinore.config.DeterminOreConfig;
import com.magsnake.determinore.data.MinedMarkerStore;
import com.magsnake.determinore.gui.OreSearchScreen;
import com.magsnake.determinore.ore.OreLocator;
import com.magsnake.determinore.render.OreMarkerRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import net.minecraft.util.math.BlockPos;

public class DeterminOreClient implements ClientModInitializer {
    private static KeyBinding menuKey;
    private static KeyBinding toggleKey;
    private static KeyBinding reloadKey;

    @Override
    public void onInitializeClient() {
        DeterminOreConfig.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "determinore.key.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "determinore.key.category"
        ));

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "determinore.key.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "determinore.key.category"
        ));

        reloadKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "determinore.key.reload",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "determinore.key.category"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                client.setScreen(new OreSearchScreen());
            }

            while (toggleKey.wasPressed()) {
                DeterminOreConfig.enabled = !DeterminOreConfig.enabled;
                DeterminOreConfig.save();
                if (client.player != null) {
                    client.player.sendMessage(Text.translatable(DeterminOreConfig.enabled ? "determinore.message.toggled_on" : "determinore.message.toggled_off"), true);
                }
            }

            while (reloadKey.wasPressed()) {
                if (client.player != null) {
                    OreLocator.reload(client.player.getChunkPos());
                    client.player.sendMessage(Text.translatable("determinore.message.reloaded"), true);
                }
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("ore-finder")
                    .then(ClientCommandManager.literal("gui").executes(context -> {
                        MinecraftClient.getInstance().send(() -> {
                            MinecraftClient.getInstance().setScreen(new OreSearchScreen());
                        });
                        return 1;
                    })));
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (DeterminOreConfig.enabled) {
                OreMarkerRenderer.render(context);
            }
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.world != null) {
                // Wait for seed to be available, usually it is in integrated server, but for singleplayer we can get it
                // Actually, the client world properties doesn't always have the seed for multiplayer.
                // We'll handle seed retrieval in the locator.
                MinedMarkerStore.loadForCurrentWorld();
                OreLocator.clearCache();
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            MinedMarkerStore.save();
            OreLocator.clearCache();
        });

        // Listen for block breaks to hide markers
        // AttackBlockCallback fires before the block is broken, but on the client it's a good place to intercept block breaking intent.
        // Wait, ClientPlayerInteractionManager has a breakBlock, we can use an event or mixin.
        // Let's use AttackBlockCallback, but it doesn't guarantee the block breaks.
        // Actually, fabric-api has no event for successful client block break. Let's use a simple mixin later or just rely on block state updates.
        // Or we can poll chunk block updates, or we can just use the tick event to check block states of markers.
        // Let's use ClientTickEvents to prune mined markers periodically instead of intercepting break.
        ClientTickEvents.END_WORLD_TICK.register(world -> {
            if (DeterminOreConfig.enabled && world.getTime() % 10 == 0) {
                OreLocator.pruneMinedBlocks(world);
            }
        });
    }
}
