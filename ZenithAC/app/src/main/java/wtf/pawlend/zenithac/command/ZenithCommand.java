package wtf.pawlend.zenithac.command;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import wtf.pawlend.zenithac.ZenithAC;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ZenithCommand implements CommandExecutor {

    private final ZenithAC plugin;
    private final Set<UUID> alertsEnabled = new HashSet<>();

    public ZenithCommand(ZenithAC plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Usage: /zenithac <reload|alerts>");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("zenithac.reload")) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
                return true;
            }
            plugin.getConfigManager().reloadConfig();
            sender.sendMessage(ChatColor.GREEN + "ZenithAC configuration reloaded.");
            return true;
        }

        if (args[0].equalsIgnoreCase("alerts")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "This command can only be used by players.");
                return true;
            }
            if (!sender.hasPermission("zenithac.alerts")) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
                return true;
            }
            Player player = (Player) sender;
            UUID uuid = player.getUniqueId();
            if (alertsEnabled.contains(uuid)) {
                alertsEnabled.remove(uuid);
                player.sendMessage(ChatColor.RED + "Alerts disabled.");
            } else {
                alertsEnabled.add(uuid);
                player.sendMessage(ChatColor.GREEN + "Alerts enabled.");
            }
            return true;
        }

        return true;
    }

    public boolean areAlertsEnabled(Player player) {
        return alertsEnabled.contains(player.getUniqueId());
    }
}
