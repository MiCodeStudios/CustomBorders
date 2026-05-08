package de.plugin.customborder.storage;

import de.plugin.customborder.CustomBorderPlugin;
import de.plugin.customborder.border.BorderManager;
import de.plugin.customborder.border.CustomBorder;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public class BorderStorage {

    private final CustomBorderPlugin plugin;
    private final File dataFile;

    public BorderStorage(CustomBorderPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "borders.yml");
    }

    public void saveAll(BorderManager manager) {
        FileConfiguration config = new YamlConfiguration();

        for (CustomBorder border : manager.getAllBorders()) {
            String path = "borders." + border.getName();
            config.set(path + ".centerX", border.getCenterX());
            config.set(path + ".centerZ", border.getCenterZ());
            config.set(path + ".radius",  border.getRadius());
            config.set(path + ".world",   border.getWorldName());
        }

        try {
            config.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save borders.yml!", e);
        }
    }

    public void loadAll(BorderManager manager) {
        if (!dataFile.exists()) return;

        FileConfiguration config = YamlConfiguration.loadConfiguration(dataFile);
        if (!config.isConfigurationSection("borders")) return;

        int count = 0;
        for (String name : config.getConfigurationSection("borders").getKeys(false)) {
            String path   = "borders." + name;
            double cx     = config.getDouble(path + ".centerX");
            double cz     = config.getDouble(path + ".centerZ");
            double radius = config.getDouble(path + ".radius");
            String world  = config.getString(path + ".world");

            manager.putBorderDirect(new CustomBorder(name, cx, cz, radius, world));
            count++;
        }

        plugin.getLogger().info("Loaded " + count + " border(s) from storage.");
    }
}
