package wtf.pawlend.zenithac.manager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import wtf.pawlend.zenithac.check.Check;
import wtf.pawlend.zenithac.command.ZenithCommand;

public class AlertManager {

    private final ZenithCommand zenithCommand;

    public AlertManager(ZenithCommand zenithCommand) {
        this.zenithCommand = zenithCommand;
    }

    public void handleViolation(Check check, String debugInfo) {
        String message = ChatColor.RED + "[ZenithAC] " +
                ChatColor.GRAY + check.getPlayerData().getPlayer().getName() +
                " failed " +
                ChatColor.RED + check.getName() +
                ChatColor.GRAY + " (" + debugInfo + ")";

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("zenithac.alerts") && zenithCommand.areAlertsEnabled(staff)) {
                staff.sendMessage(message);
            }
        }
    }
}
