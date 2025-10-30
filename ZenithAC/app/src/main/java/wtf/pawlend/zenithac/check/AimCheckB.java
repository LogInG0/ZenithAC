package wtf.pawlend.zenithac.check;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.plugin.Plugin;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;
import wtf.pawlend.zenithac.util.StatisticUtil;

import java.util.ArrayList;
import java.util.List;

public class AimCheckB extends Check {

    private final double maxStdDev = 0.05;

    public AimCheckB(PlayerData playerData) {
        super(playerData, "AimB", ZenithAC.getInstance().getConfigManager().getMaxViolations("AimB"));
    }

    public void onRotation(float yaw, float pitch) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("AimB")) return;

        boolean inCombat = (System.currentTimeMillis() - playerData.getLastAttackTime()) < 1000L;
        if (!inCombat) return;

        float deltaPitch = pitch - playerData.getLastPitch();

        playerData.getCombatPitchDeltas().add((double) deltaPitch);

        if (playerData.getCombatPitchDeltas().size() == 20) {
            analyze(new ArrayList<>(playerData.getCombatPitchDeltas()));
            playerData.getCombatPitchDeltas().clear();
        }
    }

    private void analyze(List<Double> deltas) {
        double stdDev = StatisticUtil.getStandardDeviation(deltas);

        if (stdDev < maxStdDev) {
            flag(String.format("std:%.4f", stdDev));
        } else {
            decay();
        }
    }

    public static class AimCheckBPacketListener extends PacketAdapter {

        private final AimCheckB check;

        public AimCheckBPacketListener(Plugin plugin, AimCheckB check) {
            super(plugin, PacketType.Play.Client.POSITION_LOOK);
            this.check = check;
        }

        @Override
        public void onPacketReceiving(PacketEvent event) {
            float yaw = event.getPacket().getFloat().read(0);
            float pitch = event.getPacket().getFloat().read(1);
            check.onRotation(yaw, pitch);
        }
    }
}
