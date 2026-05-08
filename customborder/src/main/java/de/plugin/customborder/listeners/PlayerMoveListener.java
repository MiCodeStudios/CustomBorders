package de.plugin.customborder.listeners;

import de.plugin.customborder.CustomBorderPlugin;
import de.plugin.customborder.border.BorderManager;
import de.plugin.customborder.border.CustomBorder;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class PlayerMoveListener implements Listener {

    private static final String PREFIX = "§8[§6Border§8] §r";

    private final CustomBorderPlugin plugin;
    private final BorderManager borderManager;

    public PlayerMoveListener(CustomBorderPlugin plugin, BorderManager borderManager) {
        this.plugin = plugin;
        this.borderManager = borderManager;
    }

    /**
     * Intercepts block-level movement to immediately cancel any step that would
     * cross a border wall. The border height is enforced by checking all Y levels
     * — since the border is infinite in height, only horizontal position matters.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        // Only process when the player has moved to a new block column (optimization)
        if (event.getFrom().getBlockX() == event.getTo().getBlockX()
                && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) return;

        if (borderManager.hasBypass(event.getPlayer().getUniqueId())) return;

        for (CustomBorder border : borderManager.getAllBorders()) {
            if (!border.isInWorld(event.getPlayer().getWorld())) continue;

            boolean fromInside = border.isInside(event.getFrom());
            boolean toInside   = border.isInside(event.getTo());

            // Attempting to walk from inside to outside — block it
            if (fromInside && !toInside) {
                Location safe = border.getNearestInsideLocation(event.getTo());
                safe.setY(event.getFrom().getY());
                safe.setYaw(event.getFrom().getYaw());
                safe.setPitch(event.getFrom().getPitch());
                event.setTo(safe);
                event.getPlayer().sendMessage(PREFIX + "§cYou cannot cross the border §e\""
                        + border.getName() + "\"§c!");
                return;
            }
        }
    }

    /**
     * Handles teleports. Admin /tp commands (COMMAND cause) are allowed to cross borders
     * freely, giving admins the ability to move players to either side.
     * All other teleport causes (plugins, portals, etc.) are checked against borders.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        // Players with bypass active can go anywhere
        if (borderManager.hasBypass(event.getPlayer().getUniqueId())) return;

        // Allow command-sourced teleports (/tp) — admins are responsible
        if (event.getCause() == PlayerTeleportEvent.TeleportCause.COMMAND) return;

        // Enforce border for all other teleport types
        Location to = event.getTo();
        if (to == null) return;

        for (CustomBorder border : borderManager.getAllBorders()) {
            if (!border.isInWorld(to.getWorld())) continue;
            if (border.isInside(event.getFrom()) && border.isOutside(to)) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(PREFIX + "§cThis teleport would place you outside the border §e\""
                        + border.getName() + "\"§c.");
                return;
            }
        }
    }
}
