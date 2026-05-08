package de.plugin.customborder.border;

import org.bukkit.Location;
import org.bukkit.World;

/**
 * Represents a custom square border centered on a location.
 * The border extends from minY to minY + borderHeight, covering the full build range.
 */
public class CustomBorder {

    private final String name;
    private final double centerX;
    private final double centerZ;
    private final double radius;
    private final String worldName;

    public CustomBorder(String name, double centerX, double centerZ, double radius, String worldName) {
        this.name = name;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.radius = radius;
        this.worldName = worldName;
    }

    /**
     * Returns true if the given location is OUTSIDE this border (horizontally).
     */
    public boolean isOutside(Location loc) {
        if (!loc.getWorld().getName().equals(worldName)) return false;
        double dx = Math.abs(loc.getX() - centerX);
        double dz = Math.abs(loc.getZ() - centerZ);
        return dx > radius || dz > radius;
    }

    /**
     * Returns true if the location is inside or on the border.
     */
    public boolean isInside(Location loc) {
        if (!loc.getWorld().getName().equals(worldName)) return false;
        return !isOutside(loc);
    }

    /**
     * Returns the distance from the given location to the nearest border wall.
     * Positive = inside, negative = outside.
     */
    public double distanceToBorder(Location loc) {
        if (!loc.getWorld().getName().equals(worldName)) return Double.MAX_VALUE;
        double dx = radius - Math.abs(loc.getX() - centerX);
        double dz = radius - Math.abs(loc.getZ() - centerZ);
        return Math.min(dx, dz);
    }

    /**
     * Returns the nearest safe location inside the border.
     */
    public Location getNearestInsideLocation(Location loc) {
        double x = loc.getX();
        double z = loc.getZ();
        double margin = 1.5;

        double minX = centerX - radius + margin;
        double maxX = centerX + radius - margin;
        double minZ = centerZ - radius + margin;
        double maxZ = centerZ + radius - margin;

        x = Math.max(minX, Math.min(maxX, x));
        z = Math.max(minZ, Math.min(maxZ, z));

        return new Location(loc.getWorld(), x, loc.getY(), z, loc.getYaw(), loc.getPitch());
    }

    /**
     * Returns [x, z] pairs of border wall points near the player for particle rendering.
     * Uses borderHeight to determine how many vertical layers to show particles on.
     */
    public double[][] getNearbyBorderPoints(Location loc, double visibilityDistance, int pointCount) {
        double px = loc.getX();
        double pz = loc.getZ();

        double minX = centerX - radius;
        double maxX = centerX + radius;
        double minZ = centerZ - radius;
        double maxZ = centerZ + radius;

        java.util.List<double[]> points = new java.util.ArrayList<>();
        double step = Math.max(1.0, (visibilityDistance * 2.0) / pointCount);

        // North wall (z = minZ)
        if (Math.abs(pz - minZ) <= visibilityDistance) {
            for (double x = px - visibilityDistance; x <= px + visibilityDistance; x += step) {
                if (x >= minX && x <= maxX) points.add(new double[]{x, minZ});
            }
        }
        // South wall (z = maxZ)
        if (Math.abs(pz - maxZ) <= visibilityDistance) {
            for (double x = px - visibilityDistance; x <= px + visibilityDistance; x += step) {
                if (x >= minX && x <= maxX) points.add(new double[]{x, maxZ});
            }
        }
        // West wall (x = minX)
        if (Math.abs(px - minX) <= visibilityDistance) {
            for (double z = pz - visibilityDistance; z <= pz + visibilityDistance; z += step) {
                if (z >= minZ && z <= maxZ) points.add(new double[]{minX, z});
            }
        }
        // East wall (x = maxX)
        if (Math.abs(px - maxX) <= visibilityDistance) {
            for (double z = pz - visibilityDistance; z <= pz + visibilityDistance; z += step) {
                if (z >= minZ && z <= maxZ) points.add(new double[]{maxX, z});
            }
        }

        return points.toArray(new double[0][]);
    }

    // --- Getters ---

    public String getName() { return name; }
    public double getCenterX() { return centerX; }
    public double getCenterZ() { return centerZ; }
    public double getRadius() { return radius; }
    public String getWorldName() { return worldName; }

    public boolean isInWorld(World world) {
        return world.getName().equals(worldName);
    }
}
