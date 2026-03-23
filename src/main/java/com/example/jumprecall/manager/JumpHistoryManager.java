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
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.ShapeContext;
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
    private final Map<UUID, TraversedBlock> lastTraversedBlock;
    private final Map<UUID, TraversedBlock> activeJumpLastBlock;

    public JumpHistoryManager(ModConfig config) {
        this.config = config;
        this.playerHistories = new ConcurrentHashMap<>();
        this.wasOnGround = new ConcurrentHashMap<>();
        this.suppressNextJump = new ConcurrentHashMap<>();
        this.lastTraversedBlock = new ConcurrentHashMap<>();
        this.activeJumpLastBlock = new ConcurrentHashMap<>();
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
            lastTraversedBlock.remove(uuid);
            activeJumpLastBlock.remove(uuid);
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

        TraversedBlock traversedBlock = findTraversedBlock(player);
        if (traversedBlock != null) {
            lastTraversedBlock.put(uuid, traversedBlock);
            if (Boolean.FALSE.equals(wasOnGround.get(uuid))) {
                activeJumpLastBlock.put(uuid, traversedBlock);
            }
        }

        if (Boolean.TRUE.equals(suppressNextJump.remove(uuid))) {
            activeJumpLastBlock.remove(uuid);
            wasOnGround.put(uuid, onGround);
            return;
        }

        Boolean previous = wasOnGround.get(uuid);

        if (previous != null && previous && !onGround) {
            TraversedBlock jumpStartBlock = lastTraversedBlock.get(uuid);
            if (jumpStartBlock != null) {
                activeJumpLastBlock.put(uuid, jumpStartBlock);
            }
        } else if (previous != null && !previous && onGround) {
            recordJump(player, activeJumpLastBlock.remove(uuid));
        }

        wasOnGround.put(uuid, onGround);
    }

    public void suppressNextJump(UUID uuid) {
        suppressNextJump.put(uuid, true);
    }

    private void recordJump(ServerPlayerEntity player, TraversedBlock traversedBlock) {
        if (traversedBlock == null) {
            return;
        }

        UUID uuid = player.getUuid();
        World world = player.getWorld();

        JumpPosition position = new JumpPosition(
            traversedBlock.pos().getX() + 0.5D,
            traversedBlock.surfaceY(),
            traversedBlock.pos().getZ() + 0.5D,
            world.getRegistryKey()
        );

        Deque<JumpPosition> history = playerHistories.computeIfAbsent(uuid, k -> new LinkedList<>());
        history.addFirst(position);

        while (history.size() > config.getMaxHistorySize()) {
            history.removeLast();
        }
    }

    private TraversedBlock findTraversedBlock(ServerPlayerEntity player) {
        Box box = player.getBoundingBox();
        Box probeBox = box.expand(0.05D, 0.15D, 0.05D).offset(0.0D, -0.25D, 0.0D);
        int minX = (int) Math.floor(probeBox.minX);
        int maxX = (int) Math.floor(probeBox.maxX);
        int minY = Math.max(player.getWorld().getBottomY(), (int) Math.floor(probeBox.minY));
        int maxY = Math.min(player.getWorld().getTopY() - 1, (int) Math.floor(probeBox.maxY));
        int minZ = (int) Math.floor(probeBox.minZ);
        int maxZ = (int) Math.floor(probeBox.maxZ);

        TraversedBlock bestBlock = null;
        double bestSupportDistance = Double.MAX_VALUE;
        double bestCenterDistance = Double.MAX_VALUE;

        for (int y = maxY; y >= minY; y--) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    TraversedBlock candidate = getTraversedBlock(player, pos, probeBox);
                    if (candidate == null) {
                        continue;
                    }

                    double supportDistance = Math.abs(box.minY - candidate.surfaceY());
                    double centerDx = player.getX() - (x + 0.5D);
                    double centerDz = player.getZ() - (z + 0.5D);
                    double centerDistance = centerDx * centerDx + centerDz * centerDz;

                    if (supportDistance < bestSupportDistance - 1.0E-4D
                        || (Math.abs(supportDistance - bestSupportDistance) <= 1.0E-4D
                        && centerDistance < bestCenterDistance)) {
                        bestBlock = candidate;
                        bestSupportDistance = supportDistance;
                        bestCenterDistance = centerDistance;
                    }
                }
            }
        }

        return bestBlock;
    }

    private TraversedBlock getTraversedBlock(ServerPlayerEntity player, BlockPos pos, Box probeBox) {
        BlockState state = player.getWorld().getBlockState(pos);
        VoxelShape shape = state.getCollisionShape(player.getWorld(), pos, ShapeContext.of(player));
        if (shape.isEmpty()) {
            return null;
        }

        double bestSurfaceY = Double.NEGATIVE_INFINITY;
        boolean intersects = false;

        for (Box localBox : shape.getBoundingBoxes()) {
            Box worldBox = localBox.offset(pos);
            if (!worldBox.intersects(probeBox)) {
                continue;
            }

            intersects = true;
            if (worldBox.maxY > bestSurfaceY) {
                bestSurfaceY = worldBox.maxY;
            }
        }

        if (!intersects) {
            return null;
        }

        return new TraversedBlock(pos.toImmutable(), bestSurfaceY);
    }
    
    private double findSafeGroundY(World world, double x, double y, double z) {
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        
        int startY = (int) Math.floor(y);
        int minY = world.getBottomY();
        
        for (int checkY = startY; checkY >= minY; checkY--) {
            BlockPos pos = new BlockPos(blockX, checkY, blockZ);
            BlockState state = world.getBlockState(pos);

            if (!state.getCollisionShape(world, pos).isEmpty()) {
                return getTopSurfaceY(world, pos, state);
            }
        }
        
        return y;
    }
    
    public double findSafeTeleportY(World world, double x, double y, double z) {
        return findSafeGroundY(world, x, y, z);
    }

    private double getTopSurfaceY(World world, BlockPos pos, BlockState state) {
        VoxelShape shape = state.getCollisionShape(world, pos);
        if (shape.isEmpty()) {
            return pos.getY() + 1.0D;
        }

        double maxY = shape.getMax(net.minecraft.util.math.Direction.Axis.Y);
        return pos.getY() + maxY;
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

    private record TraversedBlock(BlockPos pos, double surfaceY) {
    }
}
