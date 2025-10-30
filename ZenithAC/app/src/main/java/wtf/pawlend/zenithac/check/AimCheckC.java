package wtf.pawlend.zenithac.check;

import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;
import wtf.pawlend.zenithac.util.MathUtil;

public class AimCheckC extends Check {

    private long lastTime;
    private float lastPitch;
    private float lastYaw;
    private final int minGcd;

    public AimCheckC(PlayerData playerData) {
        super(playerData, "AimC");
        this.minGcd = ZenithAC.getInstance().getConfigManager().getInt("checks.AimC.min-gcd", 1000);
    }

    public void onRotation(float yaw, float pitch) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("AimC")) return;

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

        if (gcd < minGcd) {
            flag("gcd:" + gcd);
        } else {
            decay();
        }

        lastTime = now;
        lastPitch = pitch;
        lastYaw = yaw;
    }
}
