package wtf.pawlend.zenithac.check;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.plugin.Plugin;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

public class AimCheckD extends Check {

    private float lastDeltaYaw;
    private float lastDeltaPitch;

    public AimCheckD(PlayerData playerData) {
        super(playerData, "AimD", ZenithAC.getInstance().getConfigManager().getMaxViolations("AimD"));
    }

    public void onRotation(float yaw, float pitch) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("AimD")) return;

        float deltaYaw = Math.abs(yaw - playerData.getLastYaw());
        float deltaPitch = Math.abs(pitch - playerData.getLastPitch());

        float accelYaw = Math.abs(deltaYaw - lastDeltaYaw);
        float accelPitch = Math.abs(deltaPitch - lastDeltaPitch);

        if (accelYaw < 0.001f && deltaYaw > 0.1f) {
            flag("yaw_accel:" + accelYaw);
        }

        if (accelPitch < 0.001f && deltaPitch > 0.1f) {
            flag("pitch_accel:" + accelPitch);
        }

        lastDeltaYaw = deltaYaw;
        lastDeltaPitch = deltaPitch;
    }

    public static class AimCheckDPacketListener extends PacketAdapter {

        private final AimCheckD check;

        public AimCheckDPacketListener(Plugin plugin, AimCheckD check) {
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
