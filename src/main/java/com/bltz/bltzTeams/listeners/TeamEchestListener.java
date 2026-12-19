package com.bltz.bltzTeams.listeners;

import com.bltz.bltzTeams.BltzTeams;
import com.bltz.bltzTeams.gui.EchestSlotUtils;
import com.bltz.bltzTeams.gui.TeamEchestGUIHolder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;

public class TeamEchestListener implements Listener {

    private final BltzTeams plugin;

    public TeamEchestListener(BltzTeams plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof TeamEchestGUIHolder)) return;

        int guiSize = plugin.getConfig().getInt("gui.team-echest.size", 36);
        for (int slot : event.getRawSlots()) {
            if (slot >= 0 && slot < guiSize && !EchestSlotUtils.isContentSlot(plugin, slot)) {
                event.setCancelled(true);
                return;
            }
        }
    }
}
