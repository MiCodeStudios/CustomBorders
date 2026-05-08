package de.plugin.customborder.commands;

import de.plugin.customborder.CustomBorderPlugin;
import de.plugin.customborder.border.BorderManager;
import de.plugin.customborder.border.CustomBorder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class BorderCommand implements CommandExecutor, TabCompleter {

    // ---- Formatting constants ----
    private static final String PREFIX  = "§8[§6Border§8] §r";
    private static final String LINE    = "§8§m                                              ";
    private static final String C_HEAD  = "§6§l";
    private static final String C_KEY   = "§e";
    private static final String C_VAL   = "§f";
    private static final String C_MUTED = "§7";
    private static final String C_OK    = "§a";
    private static final String C_ERR   = "§c";

    private final CustomBorderPlugin plugin;
    private final BorderManager borderManager;

    public BorderCommand(CustomBorderPlugin plugin, BorderManager borderManager) {
        this.plugin = plugin;
        this.borderManager = borderManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("customborder.use")) {
            sender.sendMessage(PREFIX + C_ERR + "You don't have permission to use this command.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "create"            -> handleCreate(sender, args);
            case "remove", "delete"  -> handleRemove(sender, args);
            case "list"              -> handleList(sender);
            case "info"              -> handleInfo(sender, args);
            case "pushback"          -> handlePushback(sender, args);
            case "particles"         -> handleParticles(sender, args);
            case "view"              -> handleView(sender, args);
            case "help"              -> sendHelp(sender);
            default -> sender.sendMessage(PREFIX + C_ERR + "Unknown sub-command. Use "
                    + C_KEY + "/border help" + C_ERR + " for a list.");
        }

        return true;
    }

    // ---- Sub-command handlers ----

    private void handleCreate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(PREFIX + C_ERR + "This command can only be used by a player.");
            return;
        }
        if (args.length < 3) {
            sender.sendMessage(PREFIX + C_ERR + "Usage: " + C_KEY + "/border create <name> <radius>");
            return;
        }

        String name = args[1];
        double radius;
        try {
            radius = Double.parseDouble(args[2]);
            if (radius <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            sender.sendMessage(PREFIX + C_ERR + "Invalid radius. Please provide a positive number.");
            return;
        }

        double cx    = player.getLocation().getX();
        double cz    = player.getLocation().getZ();
        String world = player.getWorld().getName();

        CustomBorder border = new CustomBorder(name, cx, cz, radius, world);

        if (!borderManager.addBorder(border)) {
            sender.sendMessage(PREFIX + C_ERR + "A border named §e\"" + name + "\"§c already exists.");
            return;
        }

        sender.sendMessage(LINE);
        sender.sendMessage(PREFIX + C_OK + "Border §e\"" + name + "\"§a created successfully!");
        sender.sendMessage(C_MUTED + "  Center:  " + C_VAL + String.format("%.1f, %.1f", cx, cz)
                + C_MUTED + "  |  Radius: " + C_VAL + radius + " blocks");
        sender.sendMessage(C_MUTED + "  Size:    " + C_VAL + (int)(radius * 2) + " x " + (int)(radius * 2) + " blocks"
                + C_MUTED + "  |  World:  " + C_VAL + world);
        sender.sendMessage(LINE);
    }

    private void handleRemove(CommandSender sender, String[] args) {
        if (!sender.hasPermission("customborder.admin")) {
            sender.sendMessage(PREFIX + C_ERR + "You need admin permission to remove borders.");
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(PREFIX + C_ERR + "Usage: " + C_KEY + "/border remove <name>");
            return;
        }

        if (borderManager.removeBorder(args[1])) {
            sender.sendMessage(PREFIX + C_OK + "Border §e\"" + args[1] + "\"§a has been deleted.");
        } else {
            sender.sendMessage(PREFIX + C_ERR + "No border named §e\"" + args[1] + "\"§c found.");
        }
    }

    private void handleList(CommandSender sender) {
        var borders = borderManager.getAllBorders();
        sender.sendMessage(LINE);
        sender.sendMessage(C_HEAD + "  Active Borders §r§8(" + borders.size() + ")");
        sender.sendMessage(LINE);
        if (borders.isEmpty()) {
            sender.sendMessage(C_MUTED + "  No borders have been defined yet.");
        } else {
            for (CustomBorder b : borders) {
                sender.sendMessage(
                        C_KEY + "  " + b.getName()
                        + C_MUTED + "  ·  Radius: " + C_VAL + (int) b.getRadius()
                        + C_MUTED + "  ·  World: " + C_VAL + b.getWorldName()
                        + C_MUTED + "  ·  Center: " + C_VAL
                        + String.format("%.0f, %.0f", b.getCenterX(), b.getCenterZ())
                );
            }
        }
        sender.sendMessage(LINE);
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(PREFIX + C_ERR + "Usage: " + C_KEY + "/border info <name>");
            return;
        }
        Optional<CustomBorder> opt = borderManager.getBorder(args[1]);
        if (opt.isEmpty()) {
            sender.sendMessage(PREFIX + C_ERR + "No border named §e\"" + args[1] + "\"§c found.");
            return;
        }
        CustomBorder b = opt.get();
        int height = plugin.getConfig().getInt("border-height", 10000);

        sender.sendMessage(LINE);
        sender.sendMessage(C_HEAD + "  Border Info — §e" + b.getName());
        sender.sendMessage(LINE);
        sender.sendMessage(C_MUTED + "  World       " + C_VAL + b.getWorldName());
        sender.sendMessage(C_MUTED + "  Center      " + C_VAL + String.format("%.2f, %.2f", b.getCenterX(), b.getCenterZ()));
        sender.sendMessage(C_MUTED + "  Radius      " + C_VAL + b.getRadius() + " blocks (half side length)");
        sender.sendMessage(C_MUTED + "  Area        " + C_VAL + (int)(b.getRadius() * 2) + " × " + (int)(b.getRadius() * 2) + " blocks");
        sender.sendMessage(C_MUTED + "  Height      " + C_VAL + height + " blocks");
        sender.sendMessage(LINE);
    }

    private void handlePushback(CommandSender sender, String[] args) {
        if (!sender.hasPermission("customborder.admin")) {
            sender.sendMessage(PREFIX + C_ERR + "You need admin permission to change pushback settings.");
            return;
        }

        if (args.length < 2) {
            // Show current pushback status
            boolean enabled = plugin.getConfig().getBoolean("pushback-enabled", true);
            double  dist    = plugin.getConfig().getDouble("pushback-distance", 3.0);
            double  str     = plugin.getConfig().getDouble("pushback-strength", 1.2);
            sender.sendMessage(LINE);
            sender.sendMessage(C_HEAD + "  Pushback Settings");
            sender.sendMessage(LINE);
            sender.sendMessage(C_MUTED + "  Status    " + (enabled ? "§aEnabled" : "§cDisabled"));
            sender.sendMessage(C_MUTED + "  Distance  " + C_VAL + dist + " blocks");
            sender.sendMessage(C_MUTED + "  Strength  " + C_VAL + str);
            sender.sendMessage(LINE);
            sender.sendMessage(C_MUTED + "  Use " + C_KEY + "/border pushback on§7/§eon"
                    + C_MUTED + " or " + C_KEY + "/border pushback distance <blocks>");
            sender.sendMessage(LINE);
            return;
        }

        switch (args[1].toLowerCase()) {
            case "on", "true", "enable" -> {
                plugin.getConfig().set("pushback-enabled", true);
                plugin.saveConfig();
                sender.sendMessage(PREFIX + C_OK + "Pushback §2enabled§a.");
            }
            case "off", "false", "disable" -> {
                plugin.getConfig().set("pushback-enabled", false);
                plugin.saveConfig();
                sender.sendMessage(PREFIX + "§cPushback §4disabled§c. Players will no longer be pushed back.");
            }
            case "distance", "dist" -> {
                if (args.length < 3) {
                    sender.sendMessage(PREFIX + C_ERR + "Usage: " + C_KEY + "/border pushback distance <blocks>");
                    return;
                }
                double dist;
                try {
                    dist = Double.parseDouble(args[2]);
                    if (dist < 0) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    sender.sendMessage(PREFIX + C_ERR + "Invalid distance. Please provide a non-negative number.");
                    return;
                }
                plugin.getConfig().set("pushback-distance", dist);
                plugin.saveConfig();
                sender.sendMessage(PREFIX + C_OK + "Pushback distance set to §e" + dist + " §ablocks.");
            }
            case "strength", "force" -> {
                if (args.length < 3) {
                    sender.sendMessage(PREFIX + C_ERR + "Usage: " + C_KEY + "/border pushback strength <value>");
                    return;
                }
                double strength;
                try {
                    strength = Double.parseDouble(args[2]);
                    if (strength <= 0) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    sender.sendMessage(PREFIX + C_ERR + "Invalid strength. Please provide a positive number.");
                    return;
                }
                plugin.getConfig().set("pushback-strength", strength);
                plugin.saveConfig();
                sender.sendMessage(PREFIX + C_OK + "Pushback strength set to §e" + strength + "§a.");
            }
            default -> sender.sendMessage(PREFIX + C_ERR + "Usage: " + C_KEY
                    + "/border pushback <on|off|distance <blocks>|strength <value>>");
        }
    }

    private void handleView(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(PREFIX + C_ERR + "This command can only be used by a player.");
            return;
        }

        double globalDefault = plugin.getConfig().getDouble("particle-visibility-distance", 10.0);
        double current = borderManager.getPlayerVisibilityDistance(player.getUniqueId());

        if (args.length < 2) {
            sender.sendMessage(PREFIX + C_MUTED + "Your border visibility distance: "
                    + C_VAL + current + " blocks"
                    + C_MUTED + " (server default: " + C_VAL + globalDefault + C_MUTED + ")");
            sender.sendMessage(PREFIX + C_MUTED + "Use " + C_KEY + "/border view <blocks>" + C_MUTED
                    + " to change, or " + C_KEY + "/border view reset" + C_MUTED + " to restore the default.");
            return;
        }

        if (args[1].equalsIgnoreCase("reset")) {
            borderManager.resetPlayerVisibilityDistance(player.getUniqueId());
            player.sendMessage(PREFIX + C_OK + "Border visibility reset to server default ("
                    + C_VAL + globalDefault + C_OK + " blocks).");
            return;
        }

        double dist;
        try {
            dist = Double.parseDouble(args[1]);
            if (dist < 1 || dist > 256) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            sender.sendMessage(PREFIX + C_ERR + "Invalid distance. Please enter a number between §e1§c and §e256§c.");
            return;
        }

        borderManager.setPlayerVisibilityDistance(player.getUniqueId(), dist);
        player.sendMessage(PREFIX + C_OK + "Border visibility distance set to §e" + dist + " §ablocks.");
        if (dist < 3) {
            player.sendMessage(PREFIX + "§7Tip: A low value means you will see the border very late. "
                    + "Consider a value of at least §f5§7.");
        }
    }

    private void handleParticles(CommandSender sender, String[] args) {
        if (!sender.hasPermission("customborder.admin")) {
            sender.sendMessage(PREFIX + C_ERR + "You need admin permission to toggle particle visibility.");
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(PREFIX + C_ERR + "This command can only be used by a player.");
            return;
        }
        if (args.length < 2) {
            boolean hidden = borderManager.hasParticlesHidden(player.getUniqueId());
            sender.sendMessage(PREFIX + C_MUTED + "Border particles are currently: "
                    + (hidden ? C_ERR + "Hidden" : C_OK + "Visible"));
            sender.sendMessage(PREFIX + C_MUTED + "Use " + C_KEY + "/border particles <on|off>" + C_MUTED + " to toggle.");
            return;
        }
        switch (args[1].toLowerCase()) {
            case "off", "hide", "false" -> {
                borderManager.setParticlesHidden(player.getUniqueId(), true);
                player.sendMessage(PREFIX + "§cBorder particles §4hidden§c. You will no longer see the border wall.");
            }
            case "on", "show", "true" -> {
                borderManager.setParticlesHidden(player.getUniqueId(), false);
                player.sendMessage(PREFIX + C_OK + "Border particles §2visible§a. You will now see the border wall.");
            }
            default -> sender.sendMessage(PREFIX + C_ERR + "Usage: " + C_KEY + "/border particles <on|off>");
        }
    }

    private void sendHelp(CommandSender sender) {
        boolean pushbackEnabled = plugin.getConfig().getBoolean("pushback-enabled", true);
        double  pushbackDist    = plugin.getConfig().getDouble("pushback-distance", 3.0);
        double  visibilityDist  = plugin.getConfig().getDouble("particle-visibility-distance", 10.0);

        sender.sendMessage(LINE);
        sender.sendMessage(C_HEAD + "  CustomBorder — Help");
        sender.sendMessage(LINE);

        sender.sendMessage(C_KEY + "  /border create <name> <radius>");
        sender.sendMessage(C_MUTED + "    Creates a square border centered on your current position.");
        sender.sendMessage(C_MUTED + "    <radius> is the half side-length in blocks.");
        sender.sendMessage("");

        sender.sendMessage(C_KEY + "  /border remove <name>");
        sender.sendMessage(C_MUTED + "    Permanently deletes a border. §8(Requires admin)");
        sender.sendMessage("");

        sender.sendMessage(C_KEY + "  /border list");
        sender.sendMessage(C_MUTED + "    Lists all active borders.");
        sender.sendMessage("");

        sender.sendMessage(C_KEY + "  /border info <name>");
        sender.sendMessage(C_MUTED + "    Shows detailed information about a specific border.");
        sender.sendMessage("");

        sender.sendMessage(C_KEY + "  /border pushback <on|off>  §8(Requires admin)");
        sender.sendMessage(C_MUTED + "    Enables or disables the pushback mechanic globally.");
        sender.sendMessage(C_MUTED + "    Currently: " + (pushbackEnabled ? "§aEnabled" : "§cDisabled"));
        sender.sendMessage("");

        sender.sendMessage(C_KEY + "  /border pushback distance <blocks>  §8(Requires admin)");
        sender.sendMessage(C_MUTED + "    Sets how close a player must be to get pushed back.");
        sender.sendMessage(C_MUTED + "    Currently: §f" + pushbackDist + " blocks");
        sender.sendMessage("");

        sender.sendMessage(C_KEY + "  /border pushback strength <value>  §8(Requires admin)");
        sender.sendMessage(C_MUTED + "    Sets the velocity force of the pushback. Default: 1.2");
        sender.sendMessage("");

        sender.sendMessage(C_KEY + "  /border view <blocks|reset>");
        sender.sendMessage(C_MUTED + "    Sets how far away you see the red particle wall.");
        sender.sendMessage(C_MUTED + "    Range: §f1–256 blocks§7. Use §freset§7 to restore the server default.");
        sender.sendMessage(C_MUTED + "    Current server default: §f"
                + plugin.getConfig().getDouble("particle-visibility-distance", 10.0) + " blocks");
        if (sender instanceof Player p) {
            sender.sendMessage(C_MUTED + "    Your current setting: §f"
                    + borderManager.getPlayerVisibilityDistance(p.getUniqueId()) + " blocks");
        }
        sender.sendMessage("");

        sender.sendMessage(C_KEY + "  /border particles <on|off>  §8(Requires admin)");
        sender.sendMessage(C_MUTED + "    Hides or shows the red particle wall for yourself.");
        sender.sendMessage(C_MUTED + "    Works independently of border bypass — even admins with");
        sender.sendMessage(C_MUTED + "    §f/borderop on§7 can still see or hide the border particles.");
        sender.sendMessage("");

        sender.sendMessage(C_KEY + "  /borderop <on|off>  §8(Requires admin)");
        sender.sendMessage(C_MUTED + "    Toggles border bypass for yourself.");
        sender.sendMessage(C_MUTED + "    Admins can also use §f/tp§7 to move players across borders.");
        sender.sendMessage("");

        sender.sendMessage(C_MUTED + "  Particles visible at: §f" + visibilityDist + " blocks");
        sender.sendMessage(C_MUTED + "  Borders are §findependent§7 of the vanilla world border.");
        sender.sendMessage(LINE);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("create", "remove", "list", "info", "pushback", "particles", "view", "help")
                    .stream().filter(s -> s.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 2) {
            switch (args[0].toLowerCase()) {
                case "remove", "delete", "info" -> {
                    return borderManager.getAllBorders().stream()
                            .map(CustomBorder::getName)
                            .filter(n -> n.startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList());
                }
                case "view" -> {
                    return Arrays.asList("reset", "5", "10", "20", "50")
                            .stream().filter(s -> s.startsWith(args[1].toLowerCase())).collect(Collectors.toList());
                }
                case "particles" -> {
                    return Arrays.asList("on", "off")
                            .stream().filter(s -> s.startsWith(args[1].toLowerCase())).collect(Collectors.toList());
                }
                case "pushback" -> {
                    return Arrays.asList("on", "off", "distance", "strength")
                            .stream().filter(s -> s.startsWith(args[1].toLowerCase())).collect(Collectors.toList());
                }
            }
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("pushback")) {
            switch (args[1].toLowerCase()) {
                case "distance" -> { return List.of("3", "5", "10"); }
                case "strength" -> { return List.of("0.5", "1.0", "1.2", "2.0"); }
            }
        }
        return new ArrayList<>();
    }
}
