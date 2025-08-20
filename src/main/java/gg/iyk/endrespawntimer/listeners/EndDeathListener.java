package gg.iyk.endrespawntimer.listeners;

import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import gg.iyk.endrespawntimer.Config;
import gg.iyk.endrespawntimer.data.PlayerDataManager;
import gg.iyk.endrespawntimer.utils.Message;

import java.util.HashMap;
import java.util.Map;

public class EndDeathListener implements Listener {

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        World world = player.getWorld();

        // Check if player died in the End
        if (world.getEnvironment() == World.Environment.THE_END) {
            // Add death to player's timer
            PlayerDataManager.addEndDeath(player);

            // Get the number of valid deaths to show correct timer
            PlayerDataManager.PlayerTimer timer = PlayerDataManager.getPlayerTimer(player.getUniqueId());
            int validDeaths = timer.getValidDeathCount();

            // Calculate what the timer duration would be (capped at max)
            int timerMinutes = Math.min(validDeaths * Config.minutesPerDeath, Config.maxMinutes);
            long timerSeconds = timerMinutes * 60L;
            String timeFormatted = Message.formatTime(timerSeconds);

            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("time_remaining", timeFormatted);

            Message.send(player, "death-message", placeholders);
        }
    }

    @EventHandler
    public void onPlayerPortal(PlayerPortalEvent event) {
        Player player = event.getPlayer();

        // Check if player is trying to enter the End
        if (event.getTo() != null && event.getTo().getWorld().getEnvironment() == World.Environment.THE_END) {
            if (!PlayerDataManager.canEnterEnd(player.getUniqueId())) {
                // Cancel the teleportation
                event.setCancelled(true);

                // Send blocked message
                PlayerDataManager.PlayerTimer timer = PlayerDataManager.getPlayerTimer(player.getUniqueId());
                long remainingSeconds = timer.getRemainingTime();
                String timeFormatted = Message.formatTime(remainingSeconds);

                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("time_remaining", timeFormatted);

                Message.send(player, "portal-blocked", placeholders);
            }
        }
    }

    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        // Check if player is trying to teleport to the End (covers /tp, ender pearls, etc.)
        if (event.getTo() != null && event.getTo().getWorld().getEnvironment() == World.Environment.THE_END) {
            if (!PlayerDataManager.canEnterEnd(player.getUniqueId())) {
                // Cancel the teleportation
                event.setCancelled(true);

                // Send blocked message
                PlayerDataManager.PlayerTimer timer = PlayerDataManager.getPlayerTimer(player.getUniqueId());
                long remainingSeconds = timer.getRemainingTime();
                String timeFormatted = Message.formatTime(remainingSeconds);

                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("time_remaining", timeFormatted);

                Message.send(player, "portal-blocked", placeholders);
            }
        }
    }
}
