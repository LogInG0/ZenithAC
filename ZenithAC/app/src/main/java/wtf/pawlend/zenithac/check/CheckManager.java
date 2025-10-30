package wtf.pawlend.zenithac.check;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketAdapter;
import org.bukkit.scheduler.BukkitRunnable;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;
import wtf.pawlend.zenithac.listener.PlayerPacketListener;

public class CheckManager {

    private final ZenithAC plugin;

    public CheckManager(ZenithAC plugin) {
        this.plugin = plugin;
        startTicking();
    }

    public void registerChecks(PlayerData playerData) {
        playerData.getChecks().add(new AimCheckA(playerData));
        playerData.getChecks().add(new AimCheckB(playerData));
        playerData.getChecks().add(new AimCheckC(playerData));
        playerData.getChecks().add(new AimCheckD(playerData));
        playerData.getChecks().add(new AimCheckE(playerData));
        playerData.getChecks().add(new ReachCheck(playerData));
        playerData.getChecks().add(new CriticalsCheckA(playerData));
        playerData.getChecks().add(new CriticalsCheckB(playerData));
        playerData.getChecks().add(new HitboxCheckA(playerData));
        playerData.getChecks().add(new ReachCheckB(playerData));
        playerData.getChecks().add(new HitMissCheck(playerData));

        PacketAdapter listener = new PlayerPacketListener(plugin, playerData);
        ProtocolLibrary.getProtocolManager().addPacketListener(listener);
        playerData.getPacketListeners().add(listener);
    }

    private void startTicking() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (PlayerData data : plugin.getPlayerDataManager().getAllPlayerData()) {
                    for (Check check : data.getChecks()) {
                        check.tick();
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
}
