package wtf.pawlend.zenithac.manager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import wtf.pawlend.zenithac.check.Check;

public class AlertManager {

    public void handleViolation(Check check, String debugInfo) {
        String message = ChatColor.RED + "[ZenithAC] " +
                ChatColor.GRAY + check.getPlayerData().getPlayer().getName() +
                " failed " +
                ChatColor.RED + check.getName() +
                ChatColor.GRAY + " (" + debugInfo + ")";

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("zenithac.alerts")) {
                staff.sendMessage(message);
            }
        }
    }
}
