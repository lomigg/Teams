package com.bltz.bltzTeams.managers;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AllyRequestManagerTest {

    @Test
    void requestExpires() {
        AllyRequestManager manager = new AllyRequestManager(1000);
        UUID from = UUID.randomUUID();
        UUID to = UUID.randomUUID();

        manager.addRequest(from, to, 0);

        assertFalse(manager.hasRequest(from, to));
        assertEquals(0, manager.removeExpired());
    }

    @Test
    void requestsAreVisibleToBothTeams() {
        AllyRequestManager manager = new AllyRequestManager(1000);
        UUID from = UUID.randomUUID();
        UUID to = UUID.randomUUID();

        manager.addRequest(from, to);

        assertTrue(manager.getRequestsForTeam(from).contains(to));
        assertTrue(manager.getRequestsForTeam(to).contains(from));
        manager.removeRequest(from, to);
        assertFalse(manager.hasRequest(from, to));
    }
}
