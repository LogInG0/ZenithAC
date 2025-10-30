package wtf.pawlend.zenithac;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketAdapter;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import wtf.pawlend.zenithac.check.CheckManager;
import wtf.pawlend.zenithac.command.ZenithCommand;
import wtf.pawlend.zenithac.data.PlayerData;
import wtf.pawlend.zenithac.data.PlayerDataManager;
import wtf.pawlend.zenithac.manager.AlertManager;
import wtf.pawlend.zenithac.manager.ConfigManager;
import wtf.pawlend.zenithac.manager.PunishmentManager;

@Getter
public class ZenithAC extends JavaPlugin implements Listener {

    private PlayerDataManager playerDataManager;
    private CheckManager checkManager;
    private AlertManager alertManager;
    private ConfigManager configManager;
    private PunishmentManager punishmentManager;

    private static ZenithAC instance;

    @Override
    public void onEnable() {
        instance = this;
        configManager = new ConfigManager(this);
        playerDataManager = new PlayerDataManager();
        checkManager = new CheckManager(this);
        ZenithCommand zenithCommand = new ZenithCommand(this);
        alertManager = new AlertManager(this, zenithCommand);
        punishmentManager = new PunishmentManager(this);

        getCommand("zenithac").setExecutor(zenithCommand);

        Bukkit.getPluginManager().registerEvents(this, this);

        for (Player player : Bukkit.getOnlinePlayers()) {
            playerDataManager.addPlayer(player);
            checkManager.registerChecks(playerDataManager.getPlayerData(player));
        }

        getLogger().info("ZenithAC enabled!");
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            playerDataManager.removePlayer(player);
        }
        getLogger().info("ZenithAC disabled!");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        playerDataManager.addPlayer(event.getPlayer());
        checkManager.registerChecks(playerDataManager.getPlayerData(event.getPlayer()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        PlayerData data = playerDataManager.getPlayerData(event.getPlayer());
        for (PacketAdapter listener : data.getPacketListeners()) {
            ProtocolLibrary.getProtocolManager().removePacketListener(listener);
        }
        playerDataManager.removePlayer(event.getPlayer());
    }

    public static ZenithAC getInstance() {
        return instance;
    }
}
