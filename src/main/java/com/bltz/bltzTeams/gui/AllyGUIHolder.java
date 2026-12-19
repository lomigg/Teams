package com.bltz.bltzTeams.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.List;
import java.util.UUID;

public class AllyGUIHolder implements InventoryHolder {

    private final UUID teamId;
    private final int page;
    private final List<UUID> displayedTeamIds;

    public AllyGUIHolder(UUID teamId, int page, List<UUID> displayedTeamIds) {
        this.teamId = teamId;
        this.page = page;
        this.displayedTeamIds = List.copyOf(displayedTeamIds);
    }

    public UUID getTeamId() {
        return teamId;
    }

    public int getPage() {
        return page;
    }

    public List<UUID> getDisplayedTeamIds() {
        return displayedTeamIds;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}
