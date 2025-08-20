package gg.iyk.endrespawntimer.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import gg.iyk.endrespawntimer.data.PlayerDataManager;
import gg.iyk.endrespawntimer.utils.Message;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ActionBarTask extends BukkitRunnable {

    private final Map<UUID, Boolean> wasLockedOut = new HashMap<>();

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID playerId = player.getUniqueId();
            PlayerDataManager.PlayerTimer timer = PlayerDataManager.getPlayerTimer(playerId);

            boolean currentlyLockedOut = timer.isLockedOut();
            Boolean wasPlayerLockedOut = wasLockedOut.get(playerId);

            if (currentlyLockedOut) {
                long remainingSeconds = timer.getRemainingTime();

                if (remainingSeconds == 0) {
                    // Timer just hit 0, show the special "0s" message
                    Message.sendActionBar(player, "timer-expired-actionbar", null);
                } else {
                    // Normal countdown
                    String timeFormatted = Message.formatTime(remainingSeconds);
                    Map<String, String> placeholders = new HashMap<>();
                    placeholders.put("time_remaining", timeFormatted);
                    Message.sendActionBar(player, "action-bar-timer", placeholders);
                }

                wasLockedOut.put(playerId, true);
            } else if (wasPlayerLockedOut != null && wasPlayerLockedOut) {
                // Player was locked out but now isn't - timer just expired
                Message.send(player, "timer-expired-chat");
                wasLockedOut.put(playerId, false);
            } else {
                // Player wasn't locked out, update tracking
                wasLockedOut.put(playerId, false);
            }
        }

        // Cleanup expired deaths
        PlayerDataManager.cleanupExpiredDeaths();

        // Cleanup tracking for offline players
        wasLockedOut.entrySet().removeIf(entry ->
                Bukkit.getPlayer(entry.getKey()) == null);
    }
}
