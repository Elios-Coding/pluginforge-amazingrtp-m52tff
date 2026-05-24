package com.pluginforge.amazingrtp.logic;

import com.pluginforge.amazingrtp.AmazingRtp;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class TeleportManager {

    private final AmazingRtp plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public TeleportManager(AmazingRtp plugin) {
        this.plugin = plugin;
    }

    public void attemptRtp(Player player, World world) {
        if (!player.hasPermission("amazingrtp.use")) {
            player.sendMessage(ChatColor.RED + "No permission!");
            return;
        }

        if (cooldowns.containsKey(player.getUniqueId())) {
            long remaining = (cooldowns.get(player.getUniqueId()) - System.currentTimeMillis()) / 1000;
            if (remaining > 0) {
                player.sendMessage(ChatColor.RED + "Please wait " + remaining + "s before RTPing again.");
                return;
            }
        }

        player.sendMessage(ChatColor.GREEN + "Searching for a safe location...");
        
        // Async search to prevent main thread lag
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Location loc = findSafeLocation(world);
            
            if (loc == null) {
                player.sendMessage(ChatColor.RED + "Could not find a safe location. Try again.");
                return;
            }

            Bukkit.getScheduler().runTask(plugin, () -> {
                player.teleport(loc);
                player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
                player.spawnParticle(Particle.PORTAL, player.getLocation().add(0, 1, 0), 50, 0.5, 1, 0.5);
                player.sendMessage(ChatColor.AQUA + "Teleported to: " + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ());
                
                int cd = plugin.getConfig().getInt("cooldown", 30);
                cooldowns.put(player.getUniqueId(), System.currentTimeMillis() + (cd * 1000L));
            });
        });
    }

    private Location findSafeLocation(World world) {
        int radius = plugin.getConfig().getInt("radius", 5000);
        int attempts = 0;

        while (attempts < 20) {
            int x = ThreadLocalRandom.current().nextInt(-radius, radius);
            int z = ThreadLocalRandom.current().nextInt(-radius, radius);
            
            // Check chunk load state safely
            int y = world.getHighestBlockYAt(x, z);
            if (y <= 0) {
                attempts++;
                continue;
            }

            Location check = new Location(world, x + 0.5, y + 1, z + 0.5);
            if (isSafe(check)) {
                return check;
            }
            attempts++;
        }
        return null;
    }

    private boolean isSafe(Location loc) {
        Block feet = loc.getBlock();
        Block ground = loc.clone().subtract(0, 1, 0).getBlock();
        
        return ground.getType().isSolid() 
            && !ground.getType().name().contains("LAVA")
            && !ground.getType().name().contains("WATER")
            && feet.getType() == Material.AIR;
    }
}
