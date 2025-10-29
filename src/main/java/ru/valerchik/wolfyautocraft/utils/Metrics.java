package ru.valerchik.wolfyautocraft.utils;

import org.bukkit.Bukkit;
import org.json.simple.JSONObject;
import ru.valerchik.wolfyautocraft.WolfyAutoCraft;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

public class Metrics {

    public static CompletableFuture<Void> sendAsync(WolfyAutoCraft plugin) {
        plugin.getLogger().info("Запущена отправка метрик...");
        return CompletableFuture.runAsync(() -> {
            try {
                URL url = new URL("https://wolfystudio.online/PluginMetrics/metrics");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("plugin", plugin.getName());
                json.put("version", plugin.getDescription().getVersion());
                json.put("players", Bukkit.getOnlinePlayers().size());
                json.put("port", Bukkit.getPort());
                json.put("server_version", Bukkit.getVersion());
                json.put("java", System.getProperty("java.version"));

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.toString().getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }

                int responseCode = conn.getResponseCode();

                try (InputStream is = conn.getInputStream()) {
                    while (is.read() != -1) {
                    }
                } catch (Exception ignored) {}

                plugin.getLogger().info("Данные отправлены. запрос: " + responseCode);
                plugin.getLogger().info("(если хотите узнать какие данные мы собираем, то напишите мне в лс (ник valerchik123) или в тех. поддержку");
                plugin.getLogger().info("на нашем сайте https://wolfystudio.online)");
            } catch (Exception e) {
                plugin.getLogger().warning("Ошибка отправки данных на сервер: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}
