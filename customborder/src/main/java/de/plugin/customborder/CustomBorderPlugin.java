package de.plugin.customborder;

import de.plugin.customborder.border.BorderManager;
import de.plugin.customborder.commands.BorderCommand;
import de.plugin.customborder.commands.BorderOpCommand;
import de.plugin.customborder.listeners.PlayerMoveListener;
import de.plugin.customborder.storage.BorderStorage;
import org.bukkit.plugin.java.JavaPlugin;

public class CustomBorderPlugin extends JavaPlugin {

    private BorderManager borderManager;
    private BorderStorage borderStorage;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.borderStorage = new BorderStorage(this);
        this.borderManager = new BorderManager(this, borderStorage);

        borderStorage.loadAll(borderManager);

        // Register commands
        BorderCommand borderCommand = new BorderCommand(this, borderManager);
        getCommand("border").setExecutor(borderCommand);
        getCommand("border").setTabCompleter(borderCommand);

        BorderOpCommand borderOpCommand = new BorderOpCommand(this, borderManager);
        getCommand("borderop").setExecutor(borderOpCommand);
        getCommand("borderop").setTabCompleter(borderOpCommand);

        // Register listeners
        getServer().getPluginManager().registerEvents(
                new PlayerMoveListener(this, borderManager), this);

        // Start periodic border-enforcement task
        borderManager.startBorderTask();

        getLogger().info("CustomBorder enabled — " + borderManager.getAllBorders().size() + " border(s) loaded.");
    }

    @Override
    public void onDisable() {
        if (borderStorage != null && borderManager != null) {
            borderStorage.saveAll(borderManager);
        }
        if (borderManager != null) {
            borderManager.stopBorderTask();
        }
        getLogger().info("CustomBorder disabled.");
    }

    public BorderManager getBorderManager() {
        return borderManager;
    }
}
