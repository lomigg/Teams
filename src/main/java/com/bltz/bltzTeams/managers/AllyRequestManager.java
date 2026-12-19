package com.bltz.bltzTeams.managers;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AllyRequestManager {

    private final Map<String, Long> requests = new ConcurrentHashMap<>();
    private final long defaultTtlMillis;

    public AllyRequestManager() {
        this(300_000L);
    }

    public AllyRequestManager(long defaultTtlMillis) {
        this.defaultTtlMillis = Math.max(1L, defaultTtlMillis);
    }

    public boolean hasRequest(UUID fromTeamId, UUID toTeamId) {
        String key = key(fromTeamId, toTeamId);
        Long expiresAt = requests.get(key);
        if (expiresAt == null) return false;
        if (expiresAt <= System.currentTimeMillis()) {
            requests.remove(key, expiresAt);
            return false;
        }
        return true;
    }

    public void addRequest(UUID fromTeamId, UUID toTeamId) {
        addRequest(fromTeamId, toTeamId, defaultTtlMillis);
    }

    public void addRequest(UUID fromTeamId, UUID toTeamId, long ttlMillis) {
        long expiresAt = ttlMillis <= 0 ? 0L : System.currentTimeMillis() + ttlMillis;
        requests.put(key(fromTeamId, toTeamId), expiresAt);
    }

    public void removeRequest(UUID fromTeamId, UUID toTeamId) {
        requests.remove(key(fromTeamId, toTeamId));
    }

    public Set<UUID> getRequestsForTeam(UUID teamId) {
        long now = System.currentTimeMillis();
        Set<UUID> result = new HashSet<>();
        requests.entrySet().removeIf(entry -> {
            if (entry.getValue() <= now) return true;
            String[] parts = entry.getKey().split(":");
            if (parts[0].equals(teamId.toString())) {
                result.add(UUID.fromString(parts[1]));
                return false;
            }
            if (parts[1].equals(teamId.toString())) {
                result.add(UUID.fromString(parts[0]));
                return false;
            }
            return false;
        });
        return result;
    }

    public int removeExpired() {
        long now = System.currentTimeMillis();
        int before = requests.size();
        requests.entrySet().removeIf(entry -> entry.getValue() <= now);
        return before - requests.size();
    }

    public void clear() {
        requests.clear();
    }

    private String key(UUID fromTeamId, UUID toTeamId) {
        return fromTeamId + ":" + toTeamId;
    }
}
