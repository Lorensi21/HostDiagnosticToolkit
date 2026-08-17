package com.Vladyslav.hosttoolkit;

import com.Vladyslav.hosttoolkit.core.ToolkitModule;
import com.Vladyslav.hosttoolkit.modules.ConfigAuditorModule;
import com.Vladyslav.hosttoolkit.modules.LogAnomalyDetectorModule;
import com.Vladyslav.hosttoolkit.modules.PerformanceMonitorModule;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public final class HostToolkitPlugin extends JavaPlugin {

    private final List<ToolkitModule> activeModules = new ArrayList<>();

    @Override
    public void onEnable() {
        registerModules();

        for (ToolkitModule module : activeModules) {
            try {
                module.onEnable(this);
                getLogger().info(String.format("Loaded module: %s", module.getModuleName()));
            } catch (Exception e) {
                getLogger().log(Level.SEVERE, String.format("Failed to initialize module: %s", module.getModuleName()), e);
            }
        }
    }

    @Override
    public void onDisable() {
        for (ToolkitModule module : activeModules) {
            try {
                module.onDisable(this);
            } catch (Exception e) {
                getLogger().log(Level.SEVERE, String.format("Failed to gracefully disable module: %s", module.getModuleName()), e);
            }
        }
        activeModules.clear();
    }

    private void registerModules() {
        activeModules.add(new ConfigAuditorModule());
        activeModules.add(new LogAnomalyDetectorModule());
        activeModules.add(new PerformanceMonitorModule());
    }
}
