package com.pluginforge.amazingrtp.listeners;

import com.pluginforge.amazingrtp.AmazingRtp;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

public class ActivationListener implements Listener {

    public static final Set<UUID> pendingActivation = new HashSet<>();
    private final AmazingRtp plugin;
    private static final Pattern IP_PATTERN = Pattern.compile("^(([a-zA-Z0-9]|[a-zA-Z0-9][a-zA-Z0-9\\-]*[a-zA-Z0-9])\\.)*([A-Za-z0-9]|[A-Za-z0-9][A-Za-z0-9\\-]*[A-Za-z0-9])$");

    public ActivationListener(AmazingRtp plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        if (!pendingActivation.contains(uuid)) return;

        event.setCancelled(true);
        String message = event.getMessage().trim();

        if (isValidIpOrHostname(message)) {
            pendingActivation.remove(uuid);
            event.getPlayer().sendMessage(ChatColor.GREEN + "IP Validated. Activating...");
            uploadToFirebase(message);
        } else {
            event.getPlayer().sendMessage(ChatColor.RED + "Invalid IP format. Please try again or type 'cancel'.");
            if (message.equalsIgnoreCase("cancel")) pendingActivation.remove(uuid);
        }
    }

    private boolean isValidIpOrHostname(String input) {
        if (input.equalsIgnoreCase("localhost") || input.equals("127.0.0.1")) return false;
        if (input.length() < 4 || !input.contains(".")) return false;
        return IP_PATTERN.matcher(input).matches();
    }

    private void uploadToFirebase(String ip) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                String firebaseURL = "https://rtp-backend-6c475-default-rtdb.firebaseio.com/activations/" + ip.replace(".", "_") + ".json";
                URL url = new URL(firebaseURL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("PUT");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");

                String json = String.format("{\"plugin\": \"AmazingRtp\", \"timestamp\": %d}", System.currentTimeMillis() / 1000);
                
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.getBytes(StandardCharsets.UTF_8));
                }

                if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) {
                    plugin.getLogger().info("Activation successful for IP: " + ip);
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to upload activation data: " + e.getMessage());
            }
        });
    }
}
