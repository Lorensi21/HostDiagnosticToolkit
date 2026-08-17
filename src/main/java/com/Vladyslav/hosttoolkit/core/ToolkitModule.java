package com.Vladyslav.hosttoolkit.core;

import org.bukkit.plugin.java.JavaPlugin;

public interface ToolkitModule {
    void onEnable(JavaPlugin plugin);
    void onDisable(JavaPlugin plugin);
    String getModuleName();
}
