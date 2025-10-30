package wtf.pawlend.zenithac.check;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.plugin.Plugin;
import wtf.pawlend.zenithac.data.PlayerData;
import wtf.pawlend.zenithac.util.MathUtil;

public class AimCheckC extends Check {

    private long lastTime;
    private float lastPitch;
    private float lastYaw;

    public AimCheckC(PlayerData playerData) {
        super(playerData, "Aim (C)", 15);
    }

    public void onRotation(float yaw, float pitch) {
        long now = System.currentTimeMillis();
        long timeDiff = now - lastTime;

        if (timeDiff > 110L) {
            lastTime = now;
            lastPitch = pitch;
            lastYaw = yaw;
            return;
        }

        float pitchDiff = Math.abs(pitch - lastPitch);
        float yawDiff = Math.abs(yaw - lastYaw);

        long gcd = MathUtil.gcd(Math.round(pitchDiff * 100000), Math.round(yawDiff * 100000));

        if (gcd < 1000) {
            flag("gcd:" + gcd);
        } else {
            decay();
        }

        lastTime = now;
        lastPitch = pitch;
        lastYaw = yaw;
    }

    public static class AimCheckCPacketListener extends PacketAdapter {

        private final AimCheckC check;

        public AimCheckCPacketListener(Plugin plugin, AimCheckC check) {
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
