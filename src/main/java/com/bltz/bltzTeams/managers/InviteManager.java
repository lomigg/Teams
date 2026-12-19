package com.bltz.bltzTeams.managers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InviteManager {

    private final Map<UUID, Map<UUID, Long>> invites = new ConcurrentHashMap<>();
    private final RateLimiter inviteRateLimiter = new RateLimiter();
    private final long defaultTtlMillis;

    public InviteManager() {
        this(300_000L);
    }

    public InviteManager(long defaultTtlMillis) {
        this.defaultTtlMillis = Math.max(1L, defaultTtlMillis);
    }

    public boolean hasInvite(UUID playerId, UUID teamId) {
        Map<UUID, Long> playerInvites = invites.get(playerId);
        if (playerInvites == null) return false;
        Long expiresAt = playerInvites.get(teamId);
        if (expiresAt == null) return false;
        if (expiresAt <= System.currentTimeMillis()) {
            removeInvite(playerId, teamId);
            return false;
        }
        return true;
    }

    public void addInvite(UUID playerId, UUID teamId) {
        addInvite(playerId, teamId, defaultTtlMillis);
    }

    public void addInvite(UUID playerId, UUID teamId, long ttlMillis) {
        long expiresAt = ttlMillis <= 0 ? 0L : System.currentTimeMillis() + ttlMillis;
        invites.computeIfAbsent(playerId, ignored -> new ConcurrentHashMap<>()).put(teamId, expiresAt);
    }

    public void removeInvite(UUID playerId, UUID teamId) {
        Map<UUID, Long> playerInvites = invites.get(playerId);
        if (playerInvites == null) return;
        playerInvites.remove(teamId);
        if (playerInvites.isEmpty()) invites.remove(playerId, playerInvites);
    }

    public void clearInvites(UUID playerId) {
        invites.remove(playerId);
    }

    public void clearInvitesForTeam(UUID teamId) {
        for (UUID playerId : invites.keySet()) {
            removeInvite(playerId, teamId);
        }
    }

    public Map<UUID, Long> getInvites(UUID playerId) {
        Map<UUID, Long> playerInvites = invites.get(playerId);
        if (playerInvites == null) return Map.of();
        Map<UUID, Long> result = new HashMap<>(playerInvites);
        result.entrySet().removeIf(entry -> entry.getValue() <= System.currentTimeMillis());
        return Map.copyOf(result);
    }

    public boolean tryAcquireInvite(UUID senderId, long cooldownMillis) {
        return inviteRateLimiter.tryAcquire(senderId, cooldownMillis);
    }

    public long getInviteRemainingMillis(UUID senderId, long cooldownMillis) {
        return inviteRateLimiter.getRemainingMillis(senderId, cooldownMillis);
    }

    public void clearInviteCooldown(UUID senderId) {
        inviteRateLimiter.clear(senderId);
    }

    public int removeExpired() {
        int removed = 0;
        long now = System.currentTimeMillis();
        for (Map<UUID, Long> playerInvites : invites.values()) {
            int before = playerInvites.size();
            playerInvites.entrySet().removeIf(entry -> entry.getValue() <= now);
            removed += before - playerInvites.size();
        }
        invites.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        return removed;
    }
}
