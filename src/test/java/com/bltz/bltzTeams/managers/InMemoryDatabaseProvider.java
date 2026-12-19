package com.bltz.bltzTeams.managers;

import com.bltz.bltzTeams.database.DatabaseProvider;
import com.bltz.bltzTeams.models.Team;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

class InMemoryDatabaseProvider implements DatabaseProvider {

    private final Map<UUID, Team> teams = new HashMap<>();
    private final Set<String> allyRequests = new HashSet<>();

    @Override
    public void init() {
    }

    @Override
    public void save() {
    }

    @Override
    public void close() {
    }

    @Override
    public List<Team> loadAllTeams() {
        return new ArrayList<>(teams.values());
    }

    @Override
    public void saveTeam(Team team) {
        teams.put(team.getTeamId(), team);
    }

    @Override
    public void deleteTeam(UUID teamId) {
        teams.remove(teamId);
    }

    @Override
    public ItemStack[] getTeamEchestItems(UUID teamId) {
        return new ItemStack[27];
    }

    @Override
    public void setTeamEchestItems(UUID teamId, ItemStack[] items) {
    }

    @Override
    public Team getTeamByName(String name) {
        return teams.values().stream()
                .filter(team -> team.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    @Override
    public Team getTeamByPlayer(UUID playerId) {
        return teams.values().stream()
                .filter(team -> team.hasMember(playerId))
                .findFirst().orElse(null);
    }

    @Override
    public Team getTeamById(UUID teamId) {
        return teams.get(teamId);
    }

    @Override
    public boolean hasAllyRequest(UUID fromTeamId, UUID toTeamId) {
        return allyRequests.contains(fromTeamId + ":" + toTeamId);
    }

    @Override
    public void addAllyRequest(UUID fromTeamId, UUID toTeamId) {
        allyRequests.add(fromTeamId + ":" + toTeamId);
    }

    @Override
    public void removeAllyRequest(UUID fromTeamId, UUID toTeamId) {
        allyRequests.remove(fromTeamId + ":" + toTeamId);
    }
}
