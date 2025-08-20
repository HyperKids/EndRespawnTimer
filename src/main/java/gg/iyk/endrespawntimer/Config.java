package gg.iyk.endrespawntimer;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import gg.iyk.endrespawntimer.utils.Message;

import java.io.File;

public class Config {

    public static YamlConfiguration messageConfig = null;
    private static EndRespawnTimer plugin;

    // Config values with defaults
    public static int minutesPerDeath = 1;
    public static int maxMinutes = 5;
    public static int decreaseAmount = 1;
    public static int decreaseInterval = 15;
    public static boolean enableMessages = true;
    public static boolean enableActionBar = true;

    public static void initialize(EndRespawnTimer pluginInstance) {
        plugin = pluginInstance;

        // Ensure config directory exists
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        // Setup main config file
        File configFile = new File(plugin.getDataFolder(), "config.yml");

        // Setup message config file
        File messageFile = new File(plugin.getDataFolder(), "messages.yml");

        // Create config.yml if it doesn't exist
        if (!configFile.exists()) {
            plugin.getLogger().info("Generating config.yml for the first time...");
            generateConfigFile();
        }

        // Create messages.yml file if it doesn't exist
        if (!messageFile.exists()) {
            plugin.getLogger().info("Generating messages.yml for the first time...");
            if (Message.generateMessagesFile(messageFile)) {
                plugin.getLogger().info("Successfully generated messages.yml");
            } else {
                plugin.getLogger().warning("Failed to generate messages.yml");
            }
        }

        // Load configurations
        reloadConfigs();
    }

    private static void generateConfigFile() {
        try {
            FileConfiguration config = plugin.getConfig();

            // Set default values
            config.set("timer.minutes-per-death", 1);
            config.set("timer.max-minutes", 5);
            config.set("timer.decrease-amount", 1);
            config.set("timer.decrease-interval", 15);
            config.set("messages.enabled", true);
            config.set("messages.action-bar-enabled", true);

            // Add header comment
            config.options().header("End Respawn Timer Configuration\n\n" +
                    "timer.minutes-per-death: Minutes added to timer for each death in the End\n" +
                    "timer.max-minutes: Maximum minutes the timer can reach\n" +
                    "timer.decrease-amount: Minutes to decrease from timer per interval\n" +
                    "timer.decrease-interval: Minutes between each decrease\n" +
                    "messages.enabled: Whether to send chat messages\n" +
                    "messages.action-bar-enabled: Whether to show countdown in action bar");

            // Save the config
            plugin.saveConfig();
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to generate config.yml: " + e.getMessage());
        }
    }

    public static void reloadConfigs() {
        // Reload main config
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        // Load config values
        minutesPerDeath = Math.max(1, config.getInt("timer.minutes-per-death", 1));
        maxMinutes = Math.max(1, config.getInt("timer.max-minutes", 5));
        decreaseAmount = Math.max(1, config.getInt("timer.decrease-amount", 1));
        decreaseInterval = Math.max(1, config.getInt("timer.decrease-interval", 15));
        enableMessages = config.getBoolean("messages.enabled", true);
        enableActionBar = config.getBoolean("messages.action-bar-enabled", true);

        // Reload message config
        messageConfig = new YamlConfiguration();
        try {
            File messageFile = new File(plugin.getDataFolder(), "messages.yml");
            if (messageFile.exists()) {
                messageConfig.load(messageFile);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to load messages.yml: " + e.getMessage());
        }

        plugin.getLogger().info("Configuration reloaded - Minutes per death: " + minutesPerDeath +
                               ", Max: " + maxMinutes + ", Decrease: " + decreaseAmount + "m/" + decreaseInterval + "m");
    }
}
