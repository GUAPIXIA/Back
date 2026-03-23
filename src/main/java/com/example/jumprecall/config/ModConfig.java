package com.example.jumprecall.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("jump-recall-mod.json");

    private int maxHistorySize = 10;
    private boolean persistentStorageEnabled = true;
    private boolean requireOperatorPermissions = false;
    private int defaultRecallOffset = 2;
    private boolean tipMessagesEnabled = true;
    private boolean safeTeleportEnabled = true;

    public static ModConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                return GSON.fromJson(json, ModConfig.class);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        ModConfig config = new ModConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getMaxHistorySize() {
        return maxHistorySize;
    }

    public void setMaxHistorySize(int maxHistorySize) {
        this.maxHistorySize = maxHistorySize;
        if (defaultRecallOffset > maxHistorySize) {
            defaultRecallOffset = maxHistorySize;
        }
        save();
    }

    public boolean isPersistentStorageEnabled() {
        return persistentStorageEnabled;
    }

    public void setPersistentStorageEnabled(boolean persistentStorageEnabled) {
        this.persistentStorageEnabled = persistentStorageEnabled;
        save();
    }

    public boolean isRequireOperatorPermissions() {
        return requireOperatorPermissions;
    }

    public void setRequireOperatorPermissions(boolean requireOperatorPermissions) {
        this.requireOperatorPermissions = requireOperatorPermissions;
        save();
    }

    public int getDefaultRecallOffset() {
        return defaultRecallOffset;
    }

    public void setDefaultRecallOffset(int defaultRecallOffset) {
        if (defaultRecallOffset < 1) {
            this.defaultRecallOffset = 1;
        } else if (defaultRecallOffset > maxHistorySize) {
            this.defaultRecallOffset = maxHistorySize;
        } else {
            this.defaultRecallOffset = defaultRecallOffset;
        }
        save();
    }

    public boolean isTipMessagesEnabled() {
        return tipMessagesEnabled;
    }

    public void setTipMessagesEnabled(boolean tipMessagesEnabled) {
        this.tipMessagesEnabled = tipMessagesEnabled;
        save();
    }

    public boolean isSafeTeleportEnabled() {
        return safeTeleportEnabled;
    }

    public void setSafeTeleportEnabled(boolean safeTeleportEnabled) {
        this.safeTeleportEnabled = safeTeleportEnabled;
        save();
    }
}
