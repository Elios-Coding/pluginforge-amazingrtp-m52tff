package com.pluginforge.amazingrtp.listeners;

import com.pluginforge.amazingrtp.AmazingRtp;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class GuiListener implements Listener {

    private final AmazingRtp plugin;

    public GuiListener(AmazingRtp plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().contains("AmazingRTP Menu")) {
            event.setCancelled(true);
            
            if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) return;
            
            if (event.getWhoClicked() instanceof Player player) {
                if (event.getCurrentItem().getType() == Material.COMPASS) {
                    player.closeInventory();
                    plugin.getTeleportManager().attemptRtp(player, player.getWorld());
                }
            }
        }
    }
}
