package com.example.jumprecall;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class JumpRecallModClient implements ClientModInitializer {
    private static final String RECALL_DEFAULT_COMMAND = "jump-recall default";
    private static KeyBinding recallLastKey;

    @Override
    public void onInitializeClient() {
        recallLastKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.jump-recall-mod.recall_last",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "category.jump-recall-mod"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (recallLastKey.wasPressed()) {
                if (client.currentScreen != null) {
                    return;
                }
                if (client.player != null && client.player.networkHandler != null) {
                    client.player.networkHandler.sendChatCommand(RECALL_DEFAULT_COMMAND);
                }
            }
        });
    }
}
