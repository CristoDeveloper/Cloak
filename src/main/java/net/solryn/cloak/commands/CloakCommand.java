package net.solryn.cloak.commands;

import net.solryn.cloak.Cloak;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CloakCommand implements CommandExecutor, TabCompleter {

    private final Cloak plugin;
    private final String infoMessage = "&#a7c7ff[Cloak] &fHiding commands with &#a7c7ffCloak v1.1.0 &fby &bcrxsto";

    public CloakCommand(Cloak plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player) || !player.hasPermission("cloak.admin")) {
            sender.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(infoMessage));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &7v" + plugin.getPluginMeta().getVersion() + " &f- Use /cloak <add|remove|mode|reload>"));
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload":
                plugin.getConfigManager().reload();
                player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fConfiguration reloaded successfully."));
                break;

            case "mode":
                if (args.length < 2) {
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fUsage: /cloak mode <blacklist|whitelist>"));
                    return true;
                }
                String mode = args[1].toUpperCase();
                if (!mode.equals("BLACKLIST") && !mode.equals("WHITELIST")) {
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fInvalid mode. Use &bblacklist &for &bwhitelist&f."));
                    return true;
                }
                plugin.getConfig().set("hiding.commands.mode", mode);
                plugin.saveConfig();
                player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fCommand hiding mode set to &b" + mode + "&f."));
                break;

            case "add":
                if (args.length < 3) {
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fUsage: /cloak add <group> <regex/command>"));
                    return true;
                }
                String groupToAdd = args[1];
                List<String> currentList = plugin.getConfig().getStringList("hiding.commands.groups." + groupToAdd + ".commands");
                
                // If the group doesn't exist in config, we might want to check or just let it be created?
                // The current logic creates it implicitly if it doesn't exist because getStringList returns empty list.
                
                String toAddInput = args[2]; // This is the command to add, e.g., "/ec"

                // Ensure the added entry is treated as an exact match pattern for commands.
                String commandToStore;
                if (toAddInput.startsWith("^") && toAddInput.endsWith("$")) {
                    commandToStore = toAddInput;
                } else if (toAddInput.startsWith("/")) {
                    commandToStore = "^" + toAddInput + "$";
                } else {
                    commandToStore = toAddInput;
                }

                if (!currentList.contains(commandToStore)) {
                    currentList.add(commandToStore);
                    plugin.getConfig().set("hiding.commands.groups." + groupToAdd + ".commands", currentList);
                    plugin.saveConfig();
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fAdded &b" + commandToStore + " &fto group &b" + groupToAdd + "&f."));
                } else {
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fThat entry is already in the list."));
                }
                break;

            case "remove":
                if (args.length < 3) {
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fUsage: /cloak remove <group> <index/regex>"));
                    return true;
                }
                String groupToRemove = args[1];
                List<String> list = plugin.getConfig().getStringList("hiding.commands.groups." + groupToRemove + ".commands");
                String toRemove = args[2];
                if (list.remove(toRemove)) {
                    plugin.getConfig().set("hiding.commands.groups." + groupToRemove + ".commands", list);
                    plugin.saveConfig();
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fRemoved &b" + toRemove + " &fom group &b" + groupToRemove + "&f."));
                } else {
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fEntry not found in the list."));
                }
                break;

            default:
                player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize("&bCloak &8» &fUnknown subcommand. Use /cloak <add|remove|mode|reload>"));
                break;
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("cloak.admin")) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            return Arrays.asList("add", "remove", "mode", "reload").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("mode")) {
                return Arrays.asList("blacklist", "whitelist").stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (sub.equals("add") || sub.equals("remove")) {
                org.bukkit.configuration.ConfigurationSection groups = plugin.getConfig().getConfigurationSection("hiding.commands.groups");
                if (groups != null) {
                    return groups.getKeys(false).stream()
                            .filter(s -> s.startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList());
                }
            }
        }

        if (args.length == 3) {
            String sub = args[0].toLowerCase();
            if (sub.equals("remove") || sub.equals("add")) {
                String group = args[1];
                return plugin.getConfig().getStringList("hiding.commands.groups." + group + ".commands").stream()
                        .filter(s -> s.startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }

        return new ArrayList<>();
    }
}
