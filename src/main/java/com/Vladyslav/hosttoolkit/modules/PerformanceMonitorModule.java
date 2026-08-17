package com.Vladyslav.hosttoolkit.modules;

import com.Vladyslav.hosttoolkit.core.ToolkitModule;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class PerformanceMonitorModule implements ToolkitModule {

    private static final long HEAP_THRESHOLD_PERCENTAGE = 90;
    private int schedulerTaskId = -1;

    @Override
    public void onEnable(JavaPlugin plugin) {
        /*
         * Run asynchronously to prevent polling overhead on the Main Server Thread.
         * 20L * 60 = 1200 ticks = 60 seconds (execute once per minute).
         */
        schedulerTaskId = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            evaluateHeapUsage(plugin);
            evaluateServerTickRate(plugin);
        }, 1200L, 1200L).getTaskId();
    }

    @Override
    public void onDisable(JavaPlugin plugin) {
        if (schedulerTaskId != -1) {
            Bukkit.getScheduler().cancelTask(schedulerTaskId);
        }
    }

    @Override
    public String getModuleName() {
        return "PerformanceMonitor";
    }

    private void evaluateHeapUsage(JavaPlugin plugin) {
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long allocatedMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = allocatedMemory - freeMemory;

        if (maxMemory == Long.MAX_VALUE) {
            return;
        }

        long usedPercentage = (usedMemory * 100) / maxMemory;
        if (usedPercentage >= HEAP_THRESHOLD_PERCENTAGE) {
            plugin.getLogger().warning(String.format("MEMORY ALERT: JVM Heap usage is at %d%% (%d MB / %d MB)",
                    usedPercentage,
                    usedMemory / (1024 * 1024),
                    maxMemory / (1024 * 1024)));
        }
    }

    private void evaluateServerTickRate(JavaPlugin plugin) {
        double[] tps = plugin.getServer().getTPS();

        // TPS array indices: [0] = 1 min, [1] = 5 min, [2] = 15 min avg
        if (tps[0] < 17.0) {
            plugin.getLogger().warning(String.format("PERFORMANCE DEGRADATION: 1-minute TPS dropped to %.2f (Optimal: 20.0)", tps[0]));
        }
    }
}
