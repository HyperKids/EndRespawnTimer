package gg.iyk.endrespawntimer.data;

import org.bukkit.entity.Player;
import gg.iyk.endrespawntimer.Config;

import java.util.*;

public class PlayerDataManager {

    private static final Map<UUID, PlayerTimer> playerTimers = new HashMap<>();

    public static class PlayerTimer {
        private final List<Long> deathTimestamps;

        public PlayerTimer() {
            this.deathTimestamps = new ArrayList<>();
        }

        public void addDeath(long timestamp) {
            deathTimestamps.add(timestamp);
        }

        public int getValidDeathCount() {
            long currentTime = System.currentTimeMillis();
            long expireTime = Config.decreaseInterval * 60 * 1000L; // Convert to milliseconds

            // Remove deaths older than the expire time
            deathTimestamps.removeIf(timestamp -> currentTime - timestamp > expireTime);

            return deathTimestamps.size();
        }

        public boolean isLockedOut() {
            return getRemainingTime() > 0;
        }

        public long getRemainingTime() {
            int validDeaths = getValidDeathCount();
            if (validDeaths == 0) {
                return 0;
            }

            // Calculate lockout duration based on number of deaths
            int lockoutMinutes = Math.min(validDeaths * Config.minutesPerDeath, Config.maxMinutes);
            long lockoutDurationMs = lockoutMinutes * 60 * 1000L;

            // Find the most recent death to calculate lockout end time
            long currentTime = System.currentTimeMillis();
            long expireTime = Config.decreaseInterval * 60 * 1000L;

            long mostRecentDeath = deathTimestamps.stream()
                .filter(timestamp -> currentTime - timestamp <= expireTime)
                .max(Long::compareTo)
                .orElse(currentTime);

            long lockoutEndTime = mostRecentDeath + lockoutDurationMs;
            long remainingMs = lockoutEndTime - currentTime;

            if (remainingMs <= 0) {
                return 0;
            }

            // Use ceiling to always round up - if there's any time left, show at least 1 second
            return (long) Math.ceil(remainingMs / 1000.0);
        }

        public boolean hasExpiredDeaths() {
            long currentTime = System.currentTimeMillis();
            long expireTime = Config.decreaseInterval * 60 * 1000L;

            return deathTimestamps.stream()
                .anyMatch(timestamp -> currentTime - timestamp > expireTime);
        }
    }

    public static PlayerTimer getPlayerTimer(UUID playerId) {
        return playerTimers.computeIfAbsent(playerId, k -> new PlayerTimer());
    }

    public static void addEndDeath(Player player) {
        UUID playerId = player.getUniqueId();
        PlayerTimer timer = getPlayerTimer(playerId);

        long currentTime = System.currentTimeMillis();
        timer.addDeath(currentTime);
    }

    public static boolean canEnterEnd(UUID playerId) {
        PlayerTimer timer = playerTimers.get(playerId);
        if (timer == null) {
            return true;
        }
        return !timer.isLockedOut();
    }

    public static void cleanupExpiredDeaths() {
        // Clean up expired deaths and remove empty timers
        playerTimers.entrySet().removeIf(entry -> {
            PlayerTimer timer = entry.getValue();
            timer.getValidDeathCount(); // This call removes expired deaths
            return timer.deathTimestamps.isEmpty();
        });
    }
}
