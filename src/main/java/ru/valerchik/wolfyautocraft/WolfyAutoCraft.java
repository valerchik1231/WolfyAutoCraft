package ru.valerchik.wolfyautocraft;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import ru.valerchik.wolfyautocraft.config.Config;
import ru.valerchik.wolfyautocraft.listeners.AnvilListener;
import ru.valerchik.wolfyautocraft.listeners.BlockListener;
import ru.valerchik.wolfyautocraft.utils.Metrics;

public class WolfyAutoCraft extends JavaPlugin {
    private Config config;
    public static WolfyAutoCraft inst;

    @Override
    public void onEnable() {
        inst = this;

        saveDefaultConfig();

        config = new Config(this);

        getServer().getPluginManager().registerEvents(new AnvilListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockListener(this), this);

        Metrics.sendAsync(this).whenComplete((res, ex) -> {
            if (ex != null) {
                getLogger().severe("Метрики не отправлены: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () ->
                Metrics.sendAsync(this).whenComplete((res, ex) -> {
                    if (ex != null) {
                        getLogger().warning("Не удалось отправить метрики повторно: " + ex.getMessage());
                    }
                }), 72000L, 72000L);
    }

    public Config getCfg() {
        return config;
    }
}