package net.solryn.cloak.managers;

import net.solryn.cloak.Cloak;

public abstract class Manager {
    protected final Cloak plugin;

    public Manager(Cloak plugin) {
        this.plugin = plugin;
    }

    public abstract void onEnable();
    public abstract void onDisable();
    public abstract void reload();
}

