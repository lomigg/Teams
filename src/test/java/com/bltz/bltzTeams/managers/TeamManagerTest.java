package com.bltz.bltzTeams.managers;

import com.bltz.bltzTeams.models.Team;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamManagerTest {

    @Test
    void createsFindsAndDisbandsTeam() {
        TeamManager manager = new TeamManager(null, new InMemoryDatabaseProvider());
        UUID ownerId = UUID.randomUUID();

        Team team = manager.createTeam("BuildTeam", ownerId);

        assertNotNull(manager.getTeamByName("buildteam"));
        assertEquals(team.getTeamId(), manager.getTeamByPlayer(ownerId).getTeamId());
        manager.disbandTeam(team);
        assertNull(manager.getTeamById(team.getTeamId()));
        assertFalse(manager.isInTeam(ownerId));
    }

    @Test
    void renamesCaseInsensitively() {
        TeamManager manager = new TeamManager(null, new InMemoryDatabaseProvider());
        Team team = manager.createTeam("BuildTeam", UUID.randomUUID());

        assertTrue(manager.renameTeam(team, "buildteam"));
        assertEquals("buildteam", team.getName());
        assertNotNull(manager.getTeamByName("BuildTeam"));
    }

    @Test
    void sortsTeamsByPoints() {
        TeamManager manager = new TeamManager(null, new InMemoryDatabaseProvider());
        Team first = manager.createTeam("First", UUID.randomUUID());
        Team second = manager.createTeam("Second", UUID.randomUUID());
        manager.addPoints(first, 10);
        manager.addPoints(second, 20);

        assertEquals(second.getTeamId(), manager.getTeamsByPoints().get(0).getTeamId());
        assertEquals(20, manager.getTeamsByPoints().get(0).getPoints());
    }

    @Test
    void addingMemberMovesPlayerBetweenTeams() {
        TeamManager manager = new TeamManager(null, new InMemoryDatabaseProvider());
        Team first = manager.createTeam("First", UUID.randomUUID());
        Team second = manager.createTeam("Second", UUID.randomUUID());
        UUID memberId = UUID.randomUUID();
        manager.addMember(first, memberId);

        manager.addMember(second, memberId);

        assertFalse(first.hasMember(memberId));
        assertTrue(second.hasMember(memberId));
        assertEquals(second.getTeamId(), manager.getTeamByPlayer(memberId).getTeamId());
    }
}
