package net.solryn.cloak.managers;

import net.solryn.cloak.Cloak;
import net.solryn.cloak.listeners.SecurityListener;
import org.bukkit.event.HandlerList;

public class CloakSecurityManager extends Manager {

    private SecurityListener listener;

    public CloakSecurityManager(Cloak plugin) {
        super(plugin);
    }

    @Override
    public void onEnable() {
        if (listener == null) {
            listener = new SecurityListener(plugin);
        }
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        plugin.getLogger().info("SecurityManager enabled.");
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

