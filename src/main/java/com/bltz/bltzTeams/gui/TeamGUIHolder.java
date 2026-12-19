package com.bltz.bltzTeams.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

public class TeamGUIHolder implements InventoryHolder {

    private final UUID teamId;
    private final int page;

    public TeamGUIHolder(UUID teamId, int page) {
        this.teamId = teamId;
        this.page = page;
    }

    public UUID getTeamId() {
        return teamId;
    }

    public int getPage() {
        return page;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}
