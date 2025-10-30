package wtf.pawlend.zenithac.manager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.check.Check;
import wtf.pawlend.zenithac.command.ZenithCommand;

public class AlertManager {

    private final ZenithCommand zenithCommand;
    private final ZenithAC plugin;

    public AlertManager(ZenithAC plugin, ZenithCommand zenithCommand) {
        this.plugin = plugin;
        this.zenithCommand = zenithCommand;
    }

    public void handleViolation(Check check, String debugInfo) {
        String message = plugin.getConfigManager().getAlertMessage()
                .replace("%player%", check.getPlayerData().getPlayer().getName())
                .replace("%check%", check.getName())
                .replace("%vl%", String.valueOf(check.getViolationLevel()))
                .replace("%details%", debugInfo);

        message = ChatColor.translateAlternateColorCodes('&', message);

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("zenithac.alerts") && zenithCommand.areAlertsEnabled(staff)) {
                staff.sendMessage(message);
            }
        }
    }
}
