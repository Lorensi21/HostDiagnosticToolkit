package com.Vladyslav.hosttoolkit.modules;

import com.Vladyslav.hosttoolkit.core.ToolkitModule;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;

public class ConfigAuditorModule implements ToolkitModule {

    private final Map<String, String> optimizationRecommendations = new HashMap<>();

    @Override
    public void onEnable(JavaPlugin plugin) {
        auditServerProperties(plugin);
        auditSpigotConfig(plugin);
        dispatchRecommendations(plugin);
    }

    @Override
    public void onDisable(JavaPlugin plugin) {
        optimizationRecommendations.clear();
    }

    @Override
    public String getModuleName() {
        return "ConfigAuditor";
    }

    private void auditServerProperties(JavaPlugin plugin) {
        File propertiesFile = new File(plugin.getServer().getWorldContainer(), "server.properties");
        if (!propertiesFile.exists()) {
            return;
        }

        try (FileInputStream inputStream = new FileInputStream(propertiesFile)) {
            Properties properties = new Properties();
            properties.load(inputStream);

            int viewDistance = Integer.parseInt(properties.getProperty("view-distance", "10"));
            if (viewDistance > 8) {
                optimizationRecommendations.put("server.properties -> view-distance",
                        String.format("Current: %d. Recommend <= 8 to mitigate high CPU load on chunk generation.", viewDistance));
            }

            boolean syncChunkWrites = Boolean.parseBoolean(properties.getProperty("sync-chunk-writes", "true"));
            if (syncChunkWrites) {
                optimizationRecommendations.put("server.properties -> sync-chunk-writes",
                        "Current: true. Recommend 'false' to utilize asynchronous I/O chunk processing.");
            }

        } catch (IOException | NumberFormatException e) {
            plugin.getLogger().log(Level.WARNING, "I/O or parsing error while reading server.properties", e);
        }
    }

    private void auditSpigotConfig(JavaPlugin plugin) {
        File spigotFile = new File(plugin.getServer().getWorldContainer(), "spigot.yml");
        if (!spigotFile.exists()) {
            return;
        }

        YamlConfiguration spigotConfig = YamlConfiguration.loadConfiguration(spigotFile);
        int itemDespawnRate = spigotConfig.getInt("world-settings.default.item-despawn-rate", 6000);

        if (itemDespawnRate >= 6000) {
            optimizationRecommendations.put("spigot.yml -> item-despawn-rate",
                    String.format("Current: %d ticks. Recommend 3000 to drop entity iteration overhead.", itemDespawnRate));
        }
    }

    private void dispatchRecommendations(JavaPlugin plugin) {
        if (optimizationRecommendations.isEmpty()) {
            plugin.getLogger().info("Audit passed. No critical configuration bottlenecks found.");
            return;
        }

        plugin.getLogger().warning("--- Server Optimization Audit Results ---");
        optimizationRecommendations.forEach((key, value) ->
                plugin.getLogger().warning(String.format("[%s]: %s", key, value))
        );
    }
}
