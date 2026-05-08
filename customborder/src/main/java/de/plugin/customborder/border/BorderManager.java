package de.plugin.customborder.border;

import de.plugin.customborder.CustomBorderPlugin;
import de.plugin.customborder.storage.BorderStorage;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.*;

public class BorderManager {

    private final CustomBorderPlugin plugin;
    private final BorderStorage storage;

    private final Map<String, CustomBorder> borders = new LinkedHashMap<>();
    private final Set<UUID> bypassPlayers = new HashSet<>();
    private final Set<UUID> hiddenParticlePlayers = new HashSet<>();
    private final Map<UUID, Double> playerVisibilityDistance = new HashMap<>();

    private BukkitTask borderTask;

    public BorderManager(CustomBorderPlugin plugin, BorderStorage storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    // ---- Border CRUD ----

    public boolean addBorder(CustomBorder border) {
        if (borders.containsKey(border.getName().toLowerCase())) return false;
        borders.put(border.getName().toLowerCase(), border);
        storage.saveAll(this);
        return true;
    }

    public boolean removeBorder(String name) {
        if (borders.remove(name.toLowerCase()) != null) {
            storage.saveAll(this);
            return true;
        }
        return false;
    }

    public Optional<CustomBorder> getBorder(String name) {
        return Optional.ofNullable(borders.get(name.toLowerCase()));
    }

    public Collection<CustomBorder> getAllBorders() {
        return Collections.unmodifiableCollection(borders.values());
    }

    public void putBorderDirect(CustomBorder border) {
        borders.put(border.getName().toLowerCase(), border);
    }

    // ---- Bypass ----

    public void setBypass(UUID uuid, boolean bypass) {
        if (bypass) bypassPlayers.add(uuid);
        else bypassPlayers.remove(uuid);
    }

    public boolean hasBypass(UUID uuid) {
        return bypassPlayers.contains(uuid);
    }

    // ---- Particle visibility per player ----

    public void setParticlesHidden(UUID uuid, boolean hidden) {
        if (hidden) hiddenParticlePlayers.add(uuid);
        else hiddenParticlePlayers.remove(uuid);
    }

    public boolean hasParticlesHidden(UUID uuid) {
        return hiddenParticlePlayers.contains(uuid);
    }

    // ---- Per-player particle visibility distance ----

    public void setPlayerVisibilityDistance(UUID uuid, double distance) {
        playerVisibilityDistance.put(uuid, distance);
    }

    public void resetPlayerVisibilityDistance(UUID uuid) {
        playerVisibilityDistance.remove(uuid);
    }

    public double getPlayerVisibilityDistance(UUID uuid) {
        return playerVisibilityDistance.getOrDefault(uuid,
                plugin.getConfig().getDouble("particle-visibility-distance", 10.0));
    }

    // ---- Border enforcement task ----

    public void startBorderTask() {
        int interval = plugin.getConfig().getInt("check-interval", 5);
        borderTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::runBorderChecks, interval, interval);
    }

    public void stopBorderTask() {
        if (borderTask != null) borderTask.cancel();
    }

    private void runBorderChecks() {
        double visibilityDist  = plugin.getConfig().getDouble("particle-visibility-distance", 10.0);
        double pushbackDist    = plugin.getConfig().getDouble("pushback-distance", 3.0);
        double pushbackStrength = plugin.getConfig().getDouble("pushback-strength", 1.2);
        int    particleCount   = plugin.getConfig().getInt("particle-count", 8);

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            boolean bypass = hasBypass(player.getUniqueId());
            boolean hideParticles = hasParticlesHidden(player.getUniqueId());
            double  visibilityDistPlayer = getPlayerVisibilityDistance(player.getUniqueId());

            Location loc = player.getLocation();
            for (CustomBorder border : borders.values()) {
                if (!border.isInWorld(player.getWorld())) continue;

                double dist = border.distanceToBorder(loc);

                // Enforcement: only for players without bypass
                if (!bypass) {
                    // Player is outside the border – teleport back inside
                    if (dist < 0) {
                        Location safe = border.getNearestInsideLocation(loc);
                        safe.setY(loc.getWorld().getHighestBlockYAt(safe));
                        player.teleport(safe);
                        player.sendMessage("§c§lBORDER §r§cYou crossed the border §e\"" + border.getName() + "\"§c and were teleported back!");
                        continue;
                    }

                    // Very close – push back (only if pushback is enabled in config)
                    if (plugin.getConfig().getBoolean("pushback-enabled", true) && dist <= pushbackDist) {
                        pushPlayerBack(player, border, pushbackStrength);
                    }
                }

                // Particles: shown to everyone unless individually hidden
                if (!hideParticles && dist <= visibilityDistPlayer) {
                    spawnBorderParticles(player, border, visibilityDistPlayer, particleCount);
                }
            }
        }
    }

    private void spawnBorderParticles(Player player, CustomBorder border, double visibilityDist, int pointCount) {
        double[][] points = border.getNearbyBorderPoints(player.getLocation(), visibilityDist, pointCount);
        Location playerLoc = player.getLocation();
        int borderHeight = plugin.getConfig().getInt("border-height", 10000);

        // Show 5 rows of particles: 2 below eye level, eye level, 2 above
        int[] yOffsets = {-2, -1, 0, 1, 2};

        for (double[] point : points) {
            for (int dy : yOffsets) {
                double y = playerLoc.getY() + dy;
                // Clamp to world bounds
                y = Math.max(playerLoc.getWorld().getMinHeight(), Math.min(playerLoc.getWorld().getMaxHeight() - 1, y));
                Location particleLoc = new Location(
                        player.getWorld(),
                        point[0],
                        y,
                        point[1]
                );
                player.spawnParticle(
                        Particle.DUST,
                        particleLoc,
                        1, 0, 0, 0, 0,
                        new Particle.DustOptions(org.bukkit.Color.RED, 1.3f)
                );
            }
        }
    }

    private void pushPlayerBack(Player player, CustomBorder border, double strength) {
        Location loc = player.getLocation();
        double dx = border.getCenterX() - loc.getX();
        double dz = border.getCenterZ() - loc.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len == 0) return;

        Vector pushback = new Vector(dx / len * strength, 0.1, dz / len * strength);
        player.setVelocity(player.getVelocity().add(pushback));
    }
}
