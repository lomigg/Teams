package com.bltz.bltzTeams.gui;

import com.bltz.bltzTeams.BltzTeams;
import com.bltz.bltzTeams.models.Team;
import com.bltz.bltzTeams.utils.GUIItemBuilder;
import com.bltz.bltzTeams.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class TeamAllyGUI {

    private final BltzTeams plugin;
    private final Player player;
    private final int page;

    public TeamAllyGUI(BltzTeams plugin, Player player, int page) {
        this.plugin = plugin;
        this.player = player;
        this.page = Math.max(0, page);
    }

    public void open() {
        Team myTeam = plugin.getTeamManager().getTeamByPlayer(player.getUniqueId());
        if (myTeam == null) {
            plugin.getMessageUtils().sendMsg(player, "notify_no_team_ally");
            return;
        }

        int guiSize = plugin.getConfig().getInt("gui.ally-gui.gui-size", 45);
        String title = MessageUtils.colorize(
                plugin.getConfig().getString("gui.ally-gui.title", "&8Team List - Page %page%")
                        .replace("%page%", String.valueOf(page + 1)));

        List<Team> allTeams = new ArrayList<>(plugin.getTeamManager().getAllTeams());
        allTeams.removeIf(team -> team.getTeamId().equals(myTeam.getTeamId()));
        allTeams.sort(Comparator.comparing(Team::getName, String.CASE_INSENSITIVE_ORDER));

        int maxPerPage = Math.max(1, Math.min(
                plugin.getConfig().getInt("gui.ally-gui.max-teams-per-page", 27), guiSize));
        int start = page * maxPerPage;
        int end = Math.min(start + maxPerPage, allTeams.size());
        List<UUID> displayedTeamIds = new ArrayList<>();
        for (int i = start; i < end; i++) {
            displayedTeamIds.add(allTeams.get(i).getTeamId());
        }

        Inventory inv = Bukkit.createInventory(
                new AllyGUIHolder(myTeam.getTeamId(), page, displayedTeamIds), guiSize, title);
        for (int i = 0; i < guiSize; i++) {
            inv.setItem(i, GUIItemBuilder.fillItem(Material.BLACK_STAINED_GLASS_PANE));
        }

        for (int i = start; i < end; i++) {
            Team team = allTeams.get(i);
            String status;
            String statusLine = "";
            if (myTeam.isAlly(team.getTeamId())) {
                status = plugin.getConfig().getString("gui.ally-gui.items.team-status.ally", "&aAlready allied");
            } else if (plugin.getAllyRequestManager().hasRequest(myTeam.getTeamId(), team.getTeamId())) {
                status = plugin.getConfig().getString("gui.ally-gui.items.team-status.sent", "&eAlly request sent");
            } else if (plugin.getAllyRequestManager().hasRequest(team.getTeamId(), myTeam.getTeamId())) {
                status = plugin.getConfig().getString("gui.ally-gui.items.team-status.received", "&bAlly request received");
                statusLine = plugin.getConfig().getString("gui.ally-gui.items.team-status.received-accept", "&7Click to accept");
            } else {
                status = plugin.getConfig().getString("gui.ally-gui.items.team-status.no-relationship", "&7No ally relationship");
                statusLine = plugin.getConfig().getString("gui.ally-gui.items.team-status.send", "&7Click to send ally request");
            }

            List<String> lore = new ArrayList<>();
            for (String line : plugin.getConfig().getStringList("gui.ally-gui.items.team.lore")) {
                lore.add(line.replace("%owner%", team.getOwnerName())
                        .replace("%members%", String.valueOf(team.getMemberCount()))
                        .replace("%created%", "N/A")
                        .replace("%status%", status));
            }
            if (!statusLine.isEmpty()) lore.add(statusLine);

            inv.setItem(i - start, new GUIItemBuilder(Material.GLOW_ITEM_FRAME)
                    .name(plugin.getConfig().getString("gui.ally-gui.items.team.name", "&e%team%")
                            .replace("%team%", team.getName()))
                    .lore(lore).build());
        }

        int myTeamSlot = plugin.getConfig().getInt("gui.ally-gui.items.player-team.slot", 31);
        if (myTeamSlot >= 0 && myTeamSlot < guiSize) {
            List<String> allyNames = new ArrayList<>();
            for (UUID allyId : myTeam.getAllies().keySet()) {
                Team ally = plugin.getTeamManager().getTeamById(allyId);
                if (ally != null) allyNames.add("&7- &a" + ally.getName());
            }
            String alliesList = allyNames.isEmpty()
                    ? plugin.getMessageUtils().getRaw("notify_ally_list_empty") : String.join("\n", allyNames);

            Set<UUID> pending = plugin.getAllyRequestManager().getRequestsForTeam(myTeam.getTeamId());
            List<String> pendingNames = new ArrayList<>();
            for (UUID teamId : pending) {
                Team team = plugin.getTeamManager().getTeamById(teamId);
                if (team != null) pendingNames.add(team.getName());
            }
            String pendingList = pendingNames.isEmpty()
                    ? plugin.getMessageUtils().getRaw("notify_ally_pending_list_empty") : String.join(", ", pendingNames);

            List<String> myLore = new ArrayList<>();
            for (String line : plugin.getConfig().getStringList("gui.ally-gui.items.player-team.lore")) {
                myLore.add(line.replace("%owner%", myTeam.getOwnerName())
                        .replace("%members%", String.valueOf(myTeam.getMemberCount()))
                        .replace("%allies_count%", String.valueOf(myTeam.getAllies().size()))
                        .replace("%allies_list%", alliesList)
                        .replace("%pending_count%", String.valueOf(pending.size()))
                        .replace("%pending_list%", pendingList));
            }
            inv.setItem(myTeamSlot, new GUIItemBuilder(Material.IRON_HELMET)
                    .name(plugin.getConfig().getString("gui.ally-gui.items.player-team.name", "&e%team% &7(Your Team)")
                            .replace("%team%", myTeam.getName()))
                    .lore(myLore).build());
        }

        if (page > 0) {
            int prevSlot = plugin.getConfig().getInt("gui.ally-gui.items.navigation.prev.slot", 27);
            inv.setItem(prevSlot, new GUIItemBuilder(Material.ARROW)
                    .name(plugin.getConfig().getString("gui.ally-gui.items.navigation.prev.name", "&aPrevious Page"))
                    .build());
        }
        if (end < allTeams.size()) {
            int nextSlot = plugin.getConfig().getInt("gui.ally-gui.items.navigation.next.slot", 35);
            inv.setItem(nextSlot, new GUIItemBuilder(Material.ARROW)
                    .name(plugin.getConfig().getString("gui.ally-gui.items.navigation.next.name", "&aNext Page"))
                    .build());
        }

        player.openInventory(inv);
    }

    public int getPage() {
        return page;
    }
}
