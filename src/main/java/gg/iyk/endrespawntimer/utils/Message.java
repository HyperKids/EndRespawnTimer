package gg.iyk.endrespawntimer.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import gg.iyk.endrespawntimer.Config;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Message {

    private static final Map<String, String> DEFAULT_MESSAGES = new HashMap<>();

    static {
        DEFAULT_MESSAGES.put("portal-blocked", "<color:#00b6f9>Portal></color> <gray>Your recent death in the End prevents you from returning. Time remaining: <red>{time_remaining}<gray>.");
        DEFAULT_MESSAGES.put("death-message", "<color:#00b6f9>Portal></color> <gray>You died in the End, and may not return for <red>{time_remaining}<gray>.");
        DEFAULT_MESSAGES.put("action-bar-timer", "<gray>You may re-enter the End in <red>{time_remaining}<gray>.");
        DEFAULT_MESSAGES.put("timer-expired-chat", "<color:#00b6f9>Portal></color> <green>You may re-enter the End.</green>");
        DEFAULT_MESSAGES.put("timer-expired-actionbar", "<gray>You may re-enter the End in <green>0s</green>.");
    }

    public static boolean generateMessagesFile(File messageFile) {
        try {
            YamlConfiguration config = new YamlConfiguration();

            // Add header comment
            config.options().header("""
                    End Respawn Timer Messages Configuration
                    Available placeholders:
                      {time_remaining} - Formatted time remaining (e.g., "3m 15s")
                    Use MiniMessage format for colors and styling. See https://docs.advntr.dev/minimessage/ for syntax.""");
            // Set default messages
            for (Map.Entry<String, String> entry : DEFAULT_MESSAGES.entrySet()) {
                config.set("messages." + entry.getKey(), entry.getValue());
            }
            config.save(messageFile);
            return true;
        } catch (IOException e) {
            // Log error properly in production
            e.printStackTrace();
            return false;
        }
    }

    public static void send(Player player, String messageKey, Map<String, String> placeholders) {
        if (!Config.enableMessages) {
            return;
        }

        String message = getMessage(messageKey);
        if (message == null || message.isEmpty()) {
            return;
        }
        // Replace placeholders
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        // Use MiniMessage to parse and send
        MiniMessage miniMessage = MiniMessage.miniMessage();
        Component component = miniMessage.deserialize(message);
        player.sendMessage(component);
    }

    public static void send(Player player, String messageKey) {
        send(player, messageKey, null);
    }

    public static void sendActionBar(Player player, String messageKey, Map<String, String> placeholders) {
        if (!Config.enableActionBar) {
            return;
        }

        String message = getMessage(messageKey);
        if (message == null || message.isEmpty()) {
            return;
        }
        // Replace placeholders
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        // Use MiniMessage to parse and send to action bar
        MiniMessage miniMessage = MiniMessage.miniMessage();
        Component component = miniMessage.deserialize(message);
        player.sendActionBar(component);
    }

    public static String getMessage(String key) {
        if (Config.messageConfig == null) {
            return DEFAULT_MESSAGES.get(key);
        }
        String message = Config.messageConfig.getString("messages." + key);
        return message != null ? message : DEFAULT_MESSAGES.get(key);
    }

    public static String formatTime(long seconds) {
        if (seconds <= 0) {
            return "0s";
        }

        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;

        if (minutes > 0) {
            return minutes + "m " + remainingSeconds + "s";
        } else {
            return remainingSeconds + "s";
        }
    }
}
