package com.bltz.bltzTeams.gui;

import com.bltz.bltzTeams.BltzTeams;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class EchestSlotUtils {

    private EchestSlotUtils() {
    }

    public static List<Integer> getContentSlots(BltzTeams plugin) {
        int guiSize = plugin.getConfig().getInt("gui.team-echest.size", 36);
        int startCol = Math.max(0, Math.min(8, plugin.getConfig().getInt("gui.team-echest.content.start-col", 0)));
        int endCol = Math.max(startCol, Math.min(8, plugin.getConfig().getInt("gui.team-echest.content.end-col", 8)));
        int rows = Math.max(1, Math.min(guiSize / 9, plugin.getConfig().getInt("gui.team-echest.content.rows", 3)));
        List<Integer> slots = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int col = startCol; col <= endCol; col++) {
                int slot = row * 9 + col;
                if (slot < guiSize) slots.add(slot);
            }
        }
        return slots;
    }

    public static boolean isContentSlot(BltzTeams plugin, int slot) {
        return getContentSlots(plugin).contains(slot);
    }

    public static ItemStack[] extractContents(Inventory inventory, List<Integer> slots) {
        ItemStack[] items = new ItemStack[slots.size()];
        for (int i = 0; i < slots.size(); i++) {
            items[i] = inventory.getItem(slots.get(i));
        }
        return items;
    }
}
