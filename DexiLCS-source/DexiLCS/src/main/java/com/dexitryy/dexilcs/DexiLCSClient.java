package com.dexitryy.dexilcs;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DexiLCSClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("dexilcs");

    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        CrateData.load();

        // Keybind: K
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("dexilcs", "main"));
        openKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.dexilcs.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new CratesScreen());
                }
            }
        });

        // Server messages (system/game messages). Player chat is NOT counted, so nobody can fake it.
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) {
                ChatTracker.handle(message);
            }
        });
        // Some servers send broadcasts as chat packets with no player sender; accept only those.
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, timestamp) -> {
            if (sender == null) {
                ChatTracker.handle(message);
            }
        });

        // /lootcratestotal
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("lootcratestotal").executes(ctx -> {
                    ctx.getSource().sendFeedback(
                            Text.literal("[DexiLCS] ").formatted(Formatting.AQUA)
                                    .append(Text.literal("Total loot crates: ").formatted(Formatting.WHITE))
                                    .append(Text.literal(Long.toString(CrateData.getTotal()))
                                            .formatted(Formatting.GOLD, Formatting.BOLD)));
                    return 1;
                })));
    }
}
