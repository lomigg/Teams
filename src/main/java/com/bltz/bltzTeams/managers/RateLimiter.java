package com.bltz.bltzTeams.managers;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiter {

    private final Map<UUID, Long> lastUsed = new ConcurrentHashMap<>();

    public synchronized boolean tryAcquire(UUID id, long cooldownMillis) {
        if (cooldownMillis <= 0) return true;
        long now = System.currentTimeMillis();
        Long previous = lastUsed.get(id);
        if (previous != null && now - previous < cooldownMillis) return false;
        lastUsed.put(id, now);
        return true;
    }

    public long getRemainingMillis(UUID id, long cooldownMillis) {
        Long previous = lastUsed.get(id);
        if (previous == null) return 0;
        return Math.max(0, cooldownMillis - (System.currentTimeMillis() - previous));
    }

    public void clear(UUID id) {
        lastUsed.remove(id);
    }
}
