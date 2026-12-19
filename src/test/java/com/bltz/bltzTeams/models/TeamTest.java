package com.bltz.bltzTeams.models;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamTest {

    @Test
    void ownerHasAllPermissions() {
        UUID ownerId = UUID.randomUUID();
        Team team = new Team(UUID.randomUUID(), "builders", ownerId);

        for (int i = 0; i < Team.PERM_COUNT; i++) {
            assertTrue(team.hasPerm(ownerId, i));
        }
        assertEquals(1, team.getMemberCount());
    }

    @Test
    void newMemberHasDefaultPermissions() {
        Team team = new Team(UUID.randomUUID(), "builders", UUID.randomUUID());
        UUID memberId = UUID.randomUUID();
        team.addMember(memberId);

        assertTrue(team.hasPerm(memberId, Team.PERM_ECHEST));
        assertTrue(team.hasPerm(memberId, Team.PERM_TELEPORT));
        assertTrue(team.hasPerm(memberId, Team.PERM_CHAT));
        assertFalse(team.hasPerm(memberId, Team.PERM_INVITE));
    }

    @Test
    void pointsCannotBeNegative() {
        Team team = new Team(UUID.randomUUID(), "builders", UUID.randomUUID());
        team.addPoints(100);
        team.addPoints(-30);
        assertEquals(70, team.getPoints());

        team.addPoints(-100);
        assertEquals(0, team.getPoints());
    }
}
