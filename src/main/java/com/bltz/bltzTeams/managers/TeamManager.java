package com.bltz.bltzTeams.managers;

import com.bltz.bltzTeams.BltzTeams;
import com.bltz.bltzTeams.database.DatabaseProvider;
import com.bltz.bltzTeams.models.Team;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TeamManager {

    private final BltzTeams plugin;
    private final DatabaseProvider db;
    private final Map<UUID, Team> teamsById = new ConcurrentHashMap<>();
    private final Map<String, UUID> teamsByName = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> playerToTeam = new ConcurrentHashMap<>();

    public TeamManager(BltzTeams plugin, DatabaseProvider db) {
        this.plugin = plugin;
        this.db = db;
        loadAll();
    }

    public void loadAll() {
        teamsById.clear();
        teamsByName.clear();
        playerToTeam.clear();
        for (Team team : db.loadAllTeams()) {
            teamsById.put(team.getTeamId(), team);
            teamsByName.put(normalize(team.getName()), team.getTeamId());
            for (UUID memberId : team.getMembers()) {
                playerToTeam.put(memberId, team.getTeamId());
            }
        }
    }

    public Team getTeamByPlayer(UUID playerId) {
        UUID teamId = playerToTeam.get(playerId);
        return teamId == null ? null : teamsById.get(teamId);
    }

    public Team getTeamByName(String name) {
        if (name == null || name.isBlank()) return null;
        UUID teamId = teamsByName.get(normalize(name));
        return teamId == null ? null : teamsById.get(teamId);
    }

    public Team getTeamById(UUID teamId) {
        return teamsById.get(teamId);
    }

    public Collection<Team> getAllTeams() {
        return Collections.unmodifiableCollection(teamsById.values());
    }

    public List<Team> getTeamsByPoints() {
        List<Team> teams = new ArrayList<>(teamsById.values());
        teams.sort(Comparator.comparingLong(Team::getPoints).reversed()
                .thenComparing(Team::getName, String.CASE_INSENSITIVE_ORDER));
        return teams;
    }

    public Team createTeam(String name, UUID ownerId) {
        if (teamExists(name)) throw new IllegalArgumentException("Team name already exists");
        Team team = new Team(UUID.randomUUID(), name, ownerId);
        teamsById.put(team.getTeamId(), team);
        teamsByName.put(normalize(name), team.getTeamId());
        playerToTeam.put(ownerId, team.getTeamId());
        db.saveTeam(team);
        return team;
    }

    public void disbandTeam(Team team) {
        for (UUID memberId : new ArrayList<>(team.getMembers())) {
            playerToTeam.remove(memberId, team.getTeamId());
        }
        teamsByName.remove(normalize(team.getName()), team.getTeamId());
        teamsById.remove(team.getTeamId());

        if (plugin != null && plugin.getInviteManager() != null) {
            plugin.getInviteManager().clearInvitesForTeam(team.getTeamId());
        }
        if (plugin != null && plugin.getTeamInventoryManager() != null) {
            plugin.getTeamInventoryManager().clearCache(team.getTeamId());
        }

        for (Team other : teamsById.values()) {
            other.getAllies().remove(team.getTeamId());
            other.getPendingAllyRequests().remove(team.getTeamId());
            saveTeam(other);
        }
        db.deleteTeam(team.getTeamId());
    }

    public void addMember(Team team, UUID playerId) {
        UUID previousTeamId = playerToTeam.put(playerId, team.getTeamId());
        if (previousTeamId != null && !previousTeamId.equals(team.getTeamId())) {
            Team previousTeam = teamsById.get(previousTeamId);
            if (previousTeam != null) {
                previousTeam.removeMember(playerId);
                db.saveTeam(previousTeam);
            }
        }
        team.addMember(playerId);
        db.saveTeam(team);
    }

    public void removeMember(Team team, UUID playerId) {
        team.removeMember(playerId);
        playerToTeam.remove(playerId, team.getTeamId());
        db.saveTeam(team);
    }

    public void saveTeam(Team team) {
        db.saveTeam(team);
    }

    public void addPoints(Team team, long amount) {
        team.addPoints(amount);
        db.saveTeam(team);
    }

    public boolean renameTeam(Team team, String newName) {
        if (newName == null || newName.isBlank()) return false;
        UUID existingId = teamsByName.get(normalize(newName));
        if (existingId != null && !existingId.equals(team.getTeamId())) return false;
        teamsByName.remove(normalize(team.getName()), team.getTeamId());
        team.setName(newName);
        teamsByName.put(normalize(newName), team.getTeamId());
        db.saveTeam(team);
        return true;
    }

    public boolean isInTeam(UUID playerId) {
        return playerToTeam.containsKey(playerId);
    }

    public boolean teamExists(String name) {
        return name != null && teamsByName.containsKey(normalize(name));
    }

    public boolean addAlly(Team team1, Team team2) {
        if (team1.getAllies().size() >= 9 || team2.getAllies().size() >= 9) return false;
        team1.addAlly(team2.getTeamId());
        team2.addAlly(team1.getTeamId());
        db.removeAllyRequest(team1.getTeamId(), team2.getTeamId());
        db.removeAllyRequest(team2.getTeamId(), team1.getTeamId());
        db.saveTeam(team1);
        db.saveTeam(team2);
        return true;
    }

    public void removeAlly(Team team1, Team team2) {
        team1.removeAlly(team2.getTeamId());
        team2.removeAlly(team1.getTeamId());
        db.saveTeam(team1);
        db.saveTeam(team2);
    }

    public boolean areAllies(UUID teamId1, UUID teamId2) {
        Team team = teamsById.get(teamId1);
        return team != null && team.isAlly(teamId2);
    }

    public DatabaseProvider getDb() {
        return db;
    }

    private String normalize(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
