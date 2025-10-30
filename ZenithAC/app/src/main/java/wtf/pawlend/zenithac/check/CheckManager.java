package wtf.pawlend.zenithac.check;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketAdapter;
import org.bukkit.plugin.Plugin;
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
        addAimA(playerData);
        addAimB(playerData);
        addAimC(playerData);
        addAimD(playerData);
        addReach(playerData);
    }

    private void addAimA(PlayerData data) {
        AimCheckA check = new AimCheckA(data);
        checks.add(check);
        PacketAdapter listener = new AimCheckA.AimCheckAPacketListener(plugin, check);
        ProtocolLibrary.getProtocolManager().addPacketListener(listener);
        data.getPacketListeners().add(listener);
    }

    private void addAimB(PlayerData data) {
        AimCheckB check = new AimCheckB(data);
        checks.add(check);
        PacketAdapter listener = new AimCheckB.AimCheckBPacketListener(plugin, check);
        ProtocolLibrary.getProtocolManager().addPacketListener(listener);
        data.getPacketListeners().add(listener);
    }

    private void addAimC(PlayerData data) {
        AimCheckC check = new AimCheckC(data);
        checks.add(check);
        PacketAdapter listener = new AimCheckC.AimCheckCPacketListener(plugin, check);
        ProtocolLibrary.getProtocolManager().addPacketListener(listener);
        data.getPacketListeners().add(listener);
    }

    private void addAimD(PlayerData data) {
        AimCheckD check = new AimCheckD(data);
        checks.add(check);
        PacketAdapter listener = new AimCheckD.AimCheckDPacketListener(plugin, check);
        ProtocolLibrary.getProtocolManager().addPacketListener(listener);
        data.getPacketListeners().add(listener);
    }

    private void addReach(PlayerData data) {
        ReachCheck check = new ReachCheck(data);
        checks.add(check);
        PacketAdapter listener = new ReachCheck.ReachCheckPacketListener(plugin, check);
        ProtocolLibrary.getProtocolManager().addPacketListener(listener);
        data.getPacketListeners().add(listener);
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
