package com.example.bermuda;

import org.bukkit.plugin.java.JavaPlugin;

public class BermudaPlugin extends JavaPlugin {

    private Zone zone;
    private WaveManager waveManager;
    private WeeklyScheduler weeklyScheduler;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        zone = Zone.fromConfig(getConfig());
        waveManager = new WaveManager(this, zone);
        weeklyScheduler = new WeeklyScheduler(this);

        BermudaCommand cmd = new BermudaCommand(this);
        if (getCommand("bermuda") != null) {
            getCommand("bermuda").setExecutor(cmd);
            getCommand("bermuda").setTabCompleter(cmd);
        }

        getLogger().info("BermudaTriangle v1.2.0 запущен. Следующий запуск: "
                + weeklyScheduler.nextRunText());
    }

    @Override
    public void onDisable() {
        if (waveManager != null) waveManager.shutdown();
        if (weeklyScheduler != null) weeklyScheduler.shutdown();
    }

    public Zone getZone() { return zone; }
    public WaveManager getWaveManager() { return waveManager; }
    public WeeklyScheduler getWeeklyScheduler() { return weeklyScheduler; }
}
