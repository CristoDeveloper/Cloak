package net.solryn.cloak.managers;

import net.solryn.cloak.Cloak;
import net.solryn.cloak.listeners.PluginListener;
import org.bukkit.event.HandlerList;

public class PluginsManager extends Manager {

    private PluginListener listener;

    public PluginsManager(Cloak plugin) {
        super(plugin);
    }

    @Override
    public void onEnable() {
        if (listener == null) {
            listener = new PluginListener(plugin);
        }
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        plugin.getLogger().info("PluginsManager enabled.");
    }

    @Override
    public void onDisable() {
        if (listener != null) {
            HandlerList.unregisterAll(listener);
        }
    }

    @Override
    public void reload() {
    }
}

