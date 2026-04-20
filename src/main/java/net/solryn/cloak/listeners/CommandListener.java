package net.solryn.cloak.listeners;

import net.solryn.cloak.Cloak;
import net.solryn.cloak.managers.ConfigManager;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;

import java.util.Collection;

public class CommandListener implements Listener {

    private final Cloak plugin;

    public CommandListener(Cloak plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("Cloak.bypass.commands")) return;

        ConfigManager config = plugin.getConfigManager();
        if (!config.isCommandHidingEnabled()) return;

        String message = event.getMessage();
        String commandLabel = message.split(" ")[0].toLowerCase();

        if (plugin.getCommandManager().isCommandBlocked(player, message)) {
            blockCommand(event);
            return;
        }
        if (config.isOverrideUnknownCommandEnabled()) {
            if (plugin.getServer().getHelpMap().getHelpTopic(commandLabel) == null) {
                blockCommand(event);
            }
        }
    }

    private void blockCommand(PlayerCommandPreprocessEvent event) {
        event.setCancelled(true);
        String blockMsg = plugin.getConfigManager().getConfig().getString("hiding.commands.block-message", "");
        if (!blockMsg.isEmpty()) {
            event.getPlayer().sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(blockMsg));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCommandSend(PlayerCommandSendEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("Cloak.bypass.commands")) return;

        ConfigManager config = plugin.getConfigManager();
        if (!config.isCommandHidingEnabled()) return;

        Collection<String> commands = event.getCommands();
        commands.removeIf(cmd -> plugin.getCommandManager().isCommandBlocked(player, "/" + cmd));
    }
}

