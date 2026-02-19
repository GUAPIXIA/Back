package com.example.jumprecall.data;

import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

public class JumpPosition {
    private final double x;
    private final double y;
    private final double z;
    private final RegistryKey<World> dimension;
    private final long timestamp;

    public JumpPosition(double x, double y, double z, RegistryKey<World> dimension) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.dimension = dimension;
        this.timestamp = System.currentTimeMillis();
    }

    public JumpPosition(double x, double y, double z, RegistryKey<World> dimension, long timestamp) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.dimension = dimension;
        this.timestamp = timestamp;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public RegistryKey<World> getDimension() {
        return dimension;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getFormattedCoordinates() {
        return String.format("(%.1f, %.1f, %.1f)", x, y, z);
    }
}
