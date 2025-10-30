package wtf.pawlend.zenithac.check;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers;
import org.bukkit.plugin.Plugin;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;
import wtf.pawlend.zenithac.util.StatisticUtil;

import java.util.ArrayList;
import java.util.List;

public class AimCheckA extends Check {

    private final double maxDeviation = 0.09;
    private final double maxJerk = 0.12;

    public AimCheckA(PlayerData playerData) {
        super(playerData, "AimA", ZenithAC.getInstance().getConfigManager().getMaxViolations("AimA"));
    }

    public void onRotation(float yaw, float pitch) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("AimA")) return;

        boolean inCombat = (System.currentTimeMillis() - playerData.getLastAttackTime()) < 1000L;
        if (!inCombat) return;

        float deltaYaw = yaw - playerData.getLastYaw();

        playerData.getCombatYawDeltas().add((double) deltaYaw);


        if (playerData.getCombatYawDeltas().size() == 20) {
            analyze(new ArrayList<>(playerData.getCombatYawDeltas()));
            playerData.getCombatYawDeltas().clear();
        }

        playerData.setLastYaw(yaw);
        playerData.setLastPitch(pitch);
    }

    private void analyze(List<Double> deltas) {
        double deviation = StatisticUtil.getStandardDeviation(deltas);
        double jerk = StatisticUtil.getJerk(deltas);

        boolean suspicious = deviation > 0.001 && deviation < maxDeviation && jerk < maxJerk;

        if (suspicious) {
            flag(String.format("dev:%.4f jerk:%.4f", deviation, jerk));
        } else {
            decay();
        }
    }

    public static class AimCheckAPacketListener extends PacketAdapter {

        private final AimCheckA check;

        public AimCheckAPacketListener(Plugin plugin, AimCheckA check) {
            super(plugin, PacketType.Play.Client.USE_ENTITY, PacketType.Play.Client.POSITION_LOOK);
            this.check = check;
        }

        @Override
        public void onPacketReceiving(PacketEvent event) {
            if (event.getPacketType() == PacketType.Play.Client.USE_ENTITY &&
                    event.getPacket().getEntityUseActions().read(0) == EnumWrappers.EntityUseAction.ATTACK) {
                check.playerData.setLastAttackTime(System.currentTimeMillis());
            }

            if (event.getPacketType() == PacketType.Play.Client.POSITION_LOOK) {
                float yaw = event.getPacket().getFloat().read(0);
                float pitch = event.getPacket().getFloat().read(1);
                check.onRotation(yaw, pitch);
            }
        }
    }
}
