package wtf.pawlend.zenithac.check;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketAdapter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

import java.util.ArrayList;
import java.util.List;

public class CheckManager {

    private final ZenithAC plugin;
    private final List<Check> checks = new ArrayList<>();

    public CheckManager(ZenithAC plugin) {
        this.plugin = plugin;
        startTicking();
    }

    public void registerChecks(PlayerData playerData) {
        AimCheck aimCheck = new AimCheck(playerData);
        checks.add(aimCheck);
        PacketAdapter listener = new AimCheck.AimCheckPacketListener(plugin, aimCheck);
        ProtocolLibrary.getProtocolManager().addPacketListener(listener);
        playerData.getPacketListeners().add(listener);
    }

    private void startTicking() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Check check : checks) {
                    check.tick();
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
}
