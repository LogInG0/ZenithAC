package wtf.pawlend.zenithac.command;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.check.Check;
import wtf.pawlend.zenithac.data.PlayerData;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class ZenithCommand implements CommandExecutor {

    private final ZenithAC plugin;
    private final Set<UUID> alertsEnabled = new HashSet<>();

    public ZenithCommand(ZenithAC plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "help":
                sendHelp(sender);
                break;
            case "reload":
                handleReload(sender);
                break;
            case "alerts":
                handleAlerts(sender);
                break;
            case "debug":
            case "profile":
                handleProfile(sender, args);
                break;
            case "notify":
                handleNotify(sender);
                break;
            case "status":
                handleStatus(sender);
                break;
            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.RED + "--- ZenithAC Help ---");
        sender.sendMessage(ChatColor.GRAY + "/zenithac help - Shows this message.");
        sender.sendMessage(ChatColor.GRAY + "/zenithac reload - Reloads the configuration.");
        sender.sendMessage(ChatColor.GRAY + "/zenithac alerts - Toggles alerts.");
        sender.sendMessage(ChatColor.GRAY + "/zenithac profile <player> - Shows debug info for a player.");
        sender.sendMessage(ChatColor.GRAY + "/zenithac notify - Shows who has alerts enabled.");
        sender.sendMessage(ChatColor.GRAY + "/zenithac status - Shows the status of all checks.");
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("zenithac.reload")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return;
        }
        plugin.getConfigManager().reloadConfig();
        sender.sendMessage(ChatColor.GREEN + "ZenithAC configuration reloaded.");
    }

    private void handleAlerts(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players.");
            return;
        }
        if (!sender.hasPermission("zenithac.alerts")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return;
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
    }

    private void handleProfile(CommandSender sender, String[] args) {
        if (!sender.hasPermission("zenithac.debug")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /zenithac profile <player>");
            return;
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found.");
            return;
        }
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
        sender.sendMessage(ChatColor.RED + "--- Profile for " + target.getName() + " ---");
        for (Check check : data.getChecks()) {
            sender.sendMessage(ChatColor.GRAY + check.getName() + ": " + ChatColor.WHITE + check.getViolationLevel());
        }
    }

    private void handleNotify(CommandSender sender) {
        if (!sender.hasPermission("zenithac.notify")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return;
        }
        sender.sendMessage(ChatColor.RED + "--- Players with Alerts Enabled ---");
        for (UUID uuid : alertsEnabled) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                sender.sendMessage(ChatColor.GRAY + "- " + player.getName());
            }
        }
    }

    private void handleStatus(CommandSender sender) {
        if (!sender.hasPermission("zenithac.status")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return;
        }
        sender.sendMessage(ChatColor.RED + "--- Check Status ---");
        Set<String> checkNames = plugin.getPlayerDataManager().getAllPlayerData().stream()
                .flatMap(data -> data.getChecks().stream())
                .map(Check::getName)
                .collect(Collectors.toSet());

        for (String checkName : checkNames) {
            boolean enabled = plugin.getConfigManager().isCheckEnabled(checkName);
            sender.sendMessage(ChatColor.GRAY + checkName + ": " + (enabled ? ChatColor.GREEN + "Enabled" : ChatColor.RED + "Disabled"));
        }
    }

    public boolean areAlertsEnabled(Player player) {
        return alertsEnabled.contains(player.getUniqueId());
    }
}
