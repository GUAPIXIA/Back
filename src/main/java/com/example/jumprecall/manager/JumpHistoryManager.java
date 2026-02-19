package com.example.jumprecall.manager;

import com.example.jumprecall.config.ModConfig;
import com.example.jumprecall.data.JumpPosition;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class JumpHistoryManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type POSITION_LIST_TYPE = new TypeToken<List<JumpPositionData>>() {}.getType();
    private static final Path DATA_DIR = FabricLoader.getInstance().getGameDir().resolve("jump-recall-data");

    private final ModConfig config;
    private final Map<UUID, Deque<JumpPosition>> playerHistories;
    private final Map<UUID, Boolean> wasOnGround;
    private final Map<UUID, Boolean> suppressNextJump;

    public JumpHistoryManager(ModConfig config) {
        this.config = config;
        this.playerHistories = new ConcurrentHashMap<>();
        this.wasOnGround = new ConcurrentHashMap<>();
        this.suppressNextJump = new ConcurrentHashMap<>();
        registerEventListeners();
    }

    private void registerEventListeners() {
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            UUID uuid = newPlayer.getUuid();
            if (config.isPersistentStorageEnabled()) {
                loadPlayerHistory(uuid);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            UUID uuid = handler.player.getUuid();
            wasOnGround.put(uuid, handler.player.isOnGround());
            if (config.isPersistentStorageEnabled()) {
                loadPlayerHistory(uuid);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID uuid = handler.player.getUuid();
            if (config.isPersistentStorageEnabled()) {
                savePlayerHistory(uuid);
            }
            playerHistories.remove(uuid);
            wasOnGround.remove(uuid);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                checkJump(player);
            }
        });
    }

    private void checkJump(ServerPlayerEntity player) {
        UUID uuid = player.getUuid();
        boolean onGround = player.isOnGround();
        if (Boolean.TRUE.equals(suppressNextJump.remove(uuid))) {
            wasOnGround.put(uuid, onGround);
            return;
        }
        Boolean previous = wasOnGround.get(uuid);

        if (previous != null && previous && !onGround) {
            recordJump(player);
        }

        wasOnGround.put(uuid, onGround);
    }

    public void suppressNextJump(UUID uuid) {
        suppressNextJump.put(uuid, true);
    }

    private void recordJump(ServerPlayerEntity player) {
        UUID uuid = player.getUuid();
        JumpPosition position = new JumpPosition(
            player.getX(),
            player.getY(),
            player.getZ(),
            player.getWorld().getRegistryKey()
        );

        Deque<JumpPosition> history = playerHistories.computeIfAbsent(uuid, k -> new LinkedList<>());
        history.addFirst(position);

        while (history.size() > config.getMaxHistorySize()) {
            history.removeLast();
        }
    }

    public List<JumpPosition> getPlayerHistory(UUID uuid) {
        Deque<JumpPosition> history = playerHistories.get(uuid);
        if (history == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(history);
    }

    public JumpPosition getRecentJump(UUID uuid, int index) {
        List<JumpPosition> history = getPlayerHistory(uuid);
        if (index >= 0 && index < history.size()) {
            return history.get(index);
        }
        return null;
    }

    public void clearPlayerHistory(UUID uuid) {
        playerHistories.remove(uuid);
        if (config.isPersistentStorageEnabled()) {
            deletePlayerData(uuid);
        }
    }

    private void loadPlayerHistory(UUID uuid) {
        Path playerFile = DATA_DIR.resolve(uuid + ".json");
        if (Files.exists(playerFile)) {
            try {
                String json = Files.readString(playerFile);
                List<JumpPositionData> dataList = GSON.fromJson(json, POSITION_LIST_TYPE);
                if (dataList != null) {
                    Deque<JumpPosition> history = new LinkedList<>();
                    for (JumpPositionData data : dataList) {
                        RegistryKey<World> dimension = data.getDimension();
                        if (dimension != null) {
                            history.add(new JumpPosition(data.x, data.y, data.z, dimension, data.timestamp));
                        }
                    }
                    playerHistories.put(uuid, history);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void savePlayerHistory(UUID uuid) {
        Deque<JumpPosition> history = playerHistories.get(uuid);
        if (history == null || history.isEmpty()) {
            return;
        }

        try {
            Files.createDirectories(DATA_DIR);
            List<JumpPositionData> dataList = new ArrayList<>();
            for (JumpPosition pos : history) {
                dataList.add(new JumpPositionData(pos));
            }
            Path playerFile = DATA_DIR.resolve(uuid + ".json");
            Files.writeString(playerFile, GSON.toJson(dataList));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveAll() {
        for (UUID uuid : playerHistories.keySet()) {
            savePlayerHistory(uuid);
        }
    }

    private void deletePlayerData(UUID uuid) {
        Path playerFile = DATA_DIR.resolve(uuid + ".json");
        try {
            Files.deleteIfExists(playerFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class JumpPositionData {
        double x;
        double y;
        double z;
        String dimension;
        long timestamp;

        JumpPositionData(JumpPosition pos) {
            this.x = pos.getX();
            this.y = pos.getY();
            this.z = pos.getZ();
            this.dimension = pos.getDimension().getValue().toString();
            this.timestamp = pos.getTimestamp();
        }

        RegistryKey<World> getDimension() {
            try {
                return RegistryKey.of(RegistryKeys.WORLD, net.minecraft.util.Identifier.of(dimension));
            } catch (Exception e) {
                return null;
            }
        }
    }
}
