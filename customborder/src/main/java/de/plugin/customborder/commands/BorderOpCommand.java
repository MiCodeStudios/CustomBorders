package de.plugin.customborder.commands;

import de.plugin.customborder.CustomBorderPlugin;
import de.plugin.customborder.border.BorderManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BorderOpCommand implements CommandExecutor, TabCompleter {

    private static final String PREFIX = "§8[§6Border§8] §r";

    private final CustomBorderPlugin plugin;
    private final BorderManager borderManager;

    public BorderOpCommand(CustomBorderPlugin plugin, BorderManager borderManager) {
        this.plugin = plugin;
        this.borderManager = borderManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("customborder.admin")) {
            sender.sendMessage(PREFIX + "§cYou don't have permission to use this command.");
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(PREFIX + "§cThis command can only be used by a player.");
            return true;
        }
        if (args.length < 1) {
            sender.sendMessage(PREFIX + "§cUsage: §e/borderop <on|off>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "on", "true", "1" -> {
                borderManager.setBypass(player.getUniqueId(), true);
                player.sendMessage(PREFIX + "§aBorder bypass §2enabled§a. You can now freely cross all borders.");
            }
            case "off", "false", "0" -> {
                borderManager.setBypass(player.getUniqueId(), false);
                player.sendMessage(PREFIX + "§cBorder bypass §4disabled§c. Borders are now enforced for you.");
            }
            default -> player.sendMessage(PREFIX + "§cUsage: §e/borderop <on|off>");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("on", "off")
                    .stream().filter(s -> s.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }
        return List.of();
    }
}
