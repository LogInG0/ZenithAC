package wtf.pawlend.zenithac.manager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.punishments.Punishment;
import wtf.pawlend.zenithac.punishments.PunishmentType;

public class PunishmentManager {

    private final ZenithAC plugin;

    public PunishmentManager(ZenithAC plugin) {
        this.plugin = plugin;
    }

    public void executePunishment(Player player, Punishment punishment) {
        switch (punishment.getType()) {
            case COMMAND:
                for (String command : punishment.getData().getStringList("commands")) {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("%player%", player.getName()));
                }
                break;
            case ANIMATED_KICK:
                animateAndKick(player, punishment.getData().getString("message"));
                break;
            case KILL_AND_BAN:
                killAndBan(player, punishment.getData().getString("kill-message"), punishment.getData().getString("ban-command"));
                break;
        }
    }

    private void animateAndKick(Player player, String message) {
        new BukkitRunnable() {
            int i = 0;
            @Override
            public void run() {
                if (i < 20) {
                    player.setVelocity(new Vector(0, 0.5, 0));
                    player.getWorld().spawnParticle(Particle.FLAME, player.getLocation(), 10);
                } else {
                    player.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, player.getLocation(), 1);
                    player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1, 1);
                    player.kickPlayer(ChatColor.translateAlternateColorCodes('&', message));
                    this.cancel();
                }
                i++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void killAndBan(Player player, String killMessage, String banCommand) {
        player.setHealth(0.0);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', killMessage));
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), banCommand.replace("%player%", player.getName()));
    }
}
