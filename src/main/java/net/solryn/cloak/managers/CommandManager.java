package net.solryn.cloak.managers;

import net.solryn.cloak.Cloak;
import net.solryn.cloak.listeners.CommandListener;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class CommandManager extends Manager {

    private CommandListener listener;

    public CommandManager(Cloak plugin) {
        super(plugin);
    }

    @Override
    public void onEnable() {
        if (listener == null) {
            listener = new CommandListener(plugin);
        }
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        plugin.getLogger().info("CommandManager enabled.");
    }

    @Override
    public void onDisable() {
        if (listener != null) {
            HandlerList.unregisterAll(listener);
        }
    }

    @Override
    public void reload() {
        // No cache to reload, listener uses config directly
    }

    public boolean isCommandBlocked(Player player, String command) {
        if (!plugin.getConfigManager().isCommandHidingEnabled()) return false;

        List<String> commandsToMatch = getEffectiveCommandsForPlayer(player);
        String mode = plugin.getConfigManager().getConfig().getString("hiding.commands.mode", "BLACKLIST").toUpperCase();

        String commandLabel = command.split(" ")[0].toLowerCase();
        boolean match = false;
        for (String pattern : commandsToMatch) {
            try {
                Pattern p = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
                if (p.matcher(command).matches() || p.matcher(commandLabel).matches()) {
                    match = true;
                    break;
                }
            } catch (Exception e) {
                // Fallback if regex compilation fails or for simpler prefix checks
                if (command.toLowerCase().startsWith(pattern.toLowerCase())) {
                    match = true;
                    break;
                }
            }
        }

        if (mode.equals("WHITELIST")) {
            return !match;
        } else {
            return match;
        }
    }

    private List<String> getEffectiveCommandsForPlayer(Player player) {
        ConfigurationSection groups = plugin.getConfig().getConfigurationSection("hiding.commands.groups");
        if (groups == null) return new ArrayList<>();

        String bestGroupName = "default";
        int bestPriority = -1;

        for (String groupName : groups.getKeys(false)) {
            if (groupName.equals("default") || player.hasPermission("cloak.group." + groupName)) {
                int priority = groups.getInt(groupName + ".priority", 0);
                if (priority > bestPriority) {
                    bestPriority = priority;
                    bestGroupName = groupName;
                }
            }
        }

        return getCommandsForGroup(bestGroupName, groups, new HashSet<>());
    }

    private List<String> getCommandsForGroup(String groupName, ConfigurationSection groups, Set<String> visited) {
        if (visited.contains(groupName)) return new ArrayList<>(); // Prevent infinite recursion
        visited.add(groupName);

        ConfigurationSection groupSection = groups.getConfigurationSection(groupName);
        if (groupSection == null) return new ArrayList<>();

        List<String> commands = new ArrayList<>(groupSection.getStringList("commands"));
        String parent = groupSection.getString("extends");

        if (parent != null && !parent.isEmpty()) {
            commands.addAll(getCommandsForGroup(parent, groups, visited));
        }

        return commands;
    }

    @Deprecated
    public boolean isCommandBlocked(String command) {
        return false; // Not used anymore
    }
}

