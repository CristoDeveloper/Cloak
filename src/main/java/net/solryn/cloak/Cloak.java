package net.solryn.cloak;

import net.solryn.cloak.managers.CommandManager;
import net.solryn.cloak.managers.ConfigManager;
import net.solryn.cloak.managers.CloakSecurityManager;
import net.solryn.cloak.managers.Manager;
import net.solryn.cloak.managers.PluginsManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class Cloak extends JavaPlugin {

    private final List<Manager> managers = new ArrayList<>();
    
    private ConfigManager configManager;
    private CommandManager commandManager;
    private PluginsManager pluginsManager;
    private CloakSecurityManager securityManager;

    @Override
    public void onEnable() {
        net.solryn.cloak.api.CloakAPI.setPlugin(this);

        this.configManager = new ConfigManager(this);
        this.commandManager = new CommandManager(this);
        this.pluginsManager = new PluginsManager(this);
        this.securityManager = new CloakSecurityManager(this);

        managers.add(configManager);
        managers.add(commandManager);
        managers.add(pluginsManager);
        managers.add(securityManager);

        for (Manager manager : managers) {
            manager.onEnable();
        }

        getCommand("cloak").setExecutor(new net.solryn.cloak.commands.CloakCommand(this));
        getCommand("cloak").setTabCompleter(new net.solryn.cloak.commands.CloakCommand(this));
        
        getLogger().info("Cloak enabled successfully! v" + getPluginMeta().getVersion());
    }

    @Override
    public void onDisable() {
        for (Manager manager : managers) {
            manager.onDisable();
        }
        getLogger().info("Cloak disabled.");
    }
    
    public ConfigManager getConfigManager() { return configManager; }
    public CommandManager getCommandManager() { return commandManager; }
    public PluginsManager getPluginsManager() { return pluginsManager; }
    public CloakSecurityManager getSecurityManager() { return securityManager; }
}
