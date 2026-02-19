package com.example.jumprecall;

import com.example.jumprecall.command.JumpRecallCommand;
import com.example.jumprecall.config.ModConfig;
import com.example.jumprecall.manager.JumpHistoryManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JumpRecallMod implements ModInitializer {
    public static final String MOD_ID = "jump-recall-mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static JumpHistoryManager historyManager;
    private static ModConfig config;

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Jump Recall Mod");

        config = ModConfig.load();
        historyManager = new JumpHistoryManager(config);

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            JumpRecallCommand.register(dispatcher);
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            LOGGER.info("Jump Recall Mod ready");
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (config.isPersistentStorageEnabled()) {
                historyManager.saveAll();
            }
        });
    }

    public static JumpHistoryManager getHistoryManager() {
        return historyManager;
    }

    public static ModConfig getConfig() {
        return config;
    }
}
