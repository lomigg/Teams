package com.bltz.bltzTeams.managers;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InviteManagerTest {

    @Test
    void inviteCanBeAcceptedBeforeExpiry() {
        InviteManager manager = new InviteManager(1000);
        UUID playerId = UUID.randomUUID();
        UUID teamId = UUID.randomUUID();

        manager.addInvite(playerId, teamId);

        assertTrue(manager.hasInvite(playerId, teamId));
        assertEquals(1, manager.getInvites(playerId).size());
    }

    @Test
    void expiredInviteIsRejectedAndRemoved() {
        InviteManager manager = new InviteManager(1000);
        UUID playerId = UUID.randomUUID();
        UUID teamId = UUID.randomUUID();

        manager.addInvite(playerId, teamId, 0);

        assertFalse(manager.hasInvite(playerId, teamId));
        assertTrue(manager.getInvites(playerId).isEmpty());
    }

    @Test
    void removeExpiredCountsInvites() {
        InviteManager manager = new InviteManager(1000);
        UUID playerId = UUID.randomUUID();
        manager.addInvite(playerId, UUID.randomUUID(), 0);
        manager.addInvite(playerId, UUID.randomUUID());

        assertEquals(1, manager.removeExpired());
        assertEquals(1, manager.getInvites(playerId).size());
    }
}
