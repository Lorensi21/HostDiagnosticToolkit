# HostDiagnosticToolkit 🛠️

A highly optimized, modular diagnostic toolkit built for Minecraft server hosting infrastructures. 

Unlike standard gameplay plugins, this utility is designed for system administrators and hosting providers to automate server auditing, detect configuration bottlenecks, and monitor performance anomalies in real-time.

## 🚀 The Problem It Solves
Minecraft hosting support teams spend countless hours troubleshooting client servers that crash or lag due to:
1. Unoptimized `server.properties` and `spigot.yml` configurations.
2. Hidden memory leaks or infinite loops caused by poorly coded third-party plugins.
3. TPS degradation without clear origin.

## 💡 The Solution
`HostDiagnosticToolkit` hooks directly into the Paper API and the JVM root logger to provide automated triage:
*   **Config Auditor:** Automatically scans environment `.yml` and `.properties` files on startup, generating actionable recommendations to improve TPS and save RAM.
*   **Log Anomaly Detector:** Intercepts `java.util.logging` to catch critical JVM exceptions (like `OutOfMemoryError`) injected by NMS or faulty plugins.
*   **Async Performance Monitor:** Tracks JVM heap memory thresholds and TPS degradation asynchronously.

## 🏗️ Technical Architecture
*   **Platform:** Paper API (1.20.6)
*   **Language:** Java 21
*   **Design Patterns:** Modular Architecture, Dependency Injection, Observer Pattern.
*   **Build Tool:** Gradle (Kotlin DSL)
