package gg.iyk.endrespawntimer;

import org.bukkit.plugin.java.JavaPlugin;
import gg.iyk.endrespawntimer.listeners.EndDeathListener;
import gg.iyk.endrespawntimer.tasks.ActionBarTask;

public final class EndRespawnTimer extends JavaPlugin {

    private ActionBarTask actionBarTask;

    @Override
    public void onEnable() {
        // Initialize configuration
        Config.initialize(this);

        // Register event listeners
        getServer().getPluginManager().registerEvents(new EndDeathListener(), this);

        // Start action bar task (runs every second)
        actionBarTask = new ActionBarTask();
        actionBarTask.runTaskTimer(this, 0L, 20L);

        getLogger().info("End Respawn Timer plugin has been enabled!");
    }

    @Override
    public void onDisable() {
        // Cancel the action bar task
        if (actionBarTask != null) {
            actionBarTask.cancel();
        }

        getLogger().info("End Respawn Timer plugin has been disabled!");
    }
}
