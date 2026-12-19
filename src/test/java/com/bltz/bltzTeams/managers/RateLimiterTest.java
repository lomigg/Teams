package com.bltz.bltzTeams.managers;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimiterTest {

    @Test
    void rejectsActionsInsideCooldown() {
        RateLimiter limiter = new RateLimiter();
        UUID id = UUID.randomUUID();

        assertTrue(limiter.tryAcquire(id, 1000));
        assertFalse(limiter.tryAcquire(id, 1000));
        limiter.clear(id);
        assertTrue(limiter.tryAcquire(id, 1000));
    }

    @Test
    void zeroCooldownAlwaysAllows() {
        RateLimiter limiter = new RateLimiter();
        UUID id = UUID.randomUUID();

        assertTrue(limiter.tryAcquire(id, 0));
        assertTrue(limiter.tryAcquire(id, 0));
    }
}
