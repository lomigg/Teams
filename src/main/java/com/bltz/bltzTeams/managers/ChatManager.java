package com.bltz.bltzTeams.managers;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ChatManager {

    private final Set<UUID> teamChatMode = new HashSet<>();
    private final Set<UUID> chatSpyMode = new HashSet<>();
    private final RateLimiter teamChatRateLimiter = new RateLimiter();

    public boolean isInTeamChat(UUID playerId) {
        return teamChatMode.contains(playerId);
    }

    public void enableTeamChat(UUID playerId) {
        teamChatMode.add(playerId);
    }

    public void disableTeamChat(UUID playerId) {
        teamChatMode.remove(playerId);
    }

    public boolean tryAcquireTeamChat(UUID playerId, long cooldownMillis) {
        return teamChatRateLimiter.tryAcquire(playerId, cooldownMillis);
    }

    public long getTeamChatRemainingMillis(UUID playerId, long cooldownMillis) {
        return teamChatRateLimiter.getRemainingMillis(playerId, cooldownMillis);
    }

    public void clearCooldowns(UUID playerId) {
        teamChatRateLimiter.clear(playerId);
    }

    public boolean isChatSpy(UUID playerId) {
        return chatSpyMode.contains(playerId);
    }

    public void toggleChatSpy(UUID playerId) {
        if (chatSpyMode.contains(playerId)) {
            chatSpyMode.remove(playerId);
        } else {
            chatSpyMode.add(playerId);
        }
    }

    public Set<UUID> getChatSpies() {
        return chatSpyMode;
    }
}
