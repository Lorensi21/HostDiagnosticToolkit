package com.Vladyslav.hosttoolkit.modules;

import com.Vladyslav.hosttoolkit.core.ToolkitModule;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Filter;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class LogAnomalyDetectorModule implements ToolkitModule {

    private Logger rootLogger;
    private Filter previousFilter;

    @Override
    public void onEnable(JavaPlugin plugin) {
        /*
         * We capture the root Java util logger instantiated by the server.
         * This allows us to intercept all logs prior to stdout/file flushing,
         * enabling real-time detection of NMS (Net.Minecraft.Server) and plugin stack traces.
         */
        rootLogger = plugin.getServer().getLogger();
        previousFilter = rootLogger.getFilter();

        rootLogger.setFilter(record -> {
            processLogRecord(plugin, record);
            return previousFilter == null || previousFilter.isLoggable(record);
        });
    }

    @Override
    public void onDisable(JavaPlugin plugin) {
        if (rootLogger != null) {
            rootLogger.setFilter(previousFilter);
        }
    }

    @Override
    public String getModuleName() {
        return "LogAnomalyDetector";
    }

    private void processLogRecord(JavaPlugin plugin, LogRecord record) {
        Throwable exception = record.getThrown();

        if (exception != null) {
            if (exception instanceof OutOfMemoryError) {
                plugin.getLogger().severe("CRITICAL FAULT: JVM OutOfMemoryError detected. Heap dump analysis required immediately.");
            }
            if (exception instanceof StackOverflowError) {
                plugin.getLogger().severe("CRITICAL FAULT: StackOverflowError detected. Potential infinite recursion in a plugin event listener.");
            }
            return;
        }

        String message = record.getMessage();
        if (message != null && !message.isEmpty()) {
            if (message.contains("moved too quickly!") || message.contains("moved wrongly!")) {
                // In production, this data should route to an in-memory sliding window cache (e.g., Guava Cache)
                // to evaluate threshold breaches (e.g., 50 occurrences / minute) before dispatching an alert.
                plugin.getLogger().warning("ANOMALY: High movement desynchronization detected. Verify network latency or anticheat configuration.");
            }
        }
    }
}
