package wtf.pawlend.zenithac.check;

import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

public class AimCheckD extends Check {

    private float lastDeltaYaw;
    private float lastDeltaPitch;
    private final double minAccel;
    private final double minDelta;

    public AimCheckD(PlayerData playerData) {
        super(playerData, "AimD");
        this.minAccel = ZenithAC.getInstance().getConfigManager().getDouble("checks.AimD.min-accel", 0.001);
        this.minDelta = ZenithAC.getInstance().getConfigManager().getDouble("checks.AimD.min-delta", 0.1);
    }

    public void onRotation(float yaw, float pitch) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("AimD")) return;

        float deltaYaw = Math.abs(yaw - playerData.getLastYaw());
        float deltaPitch = Math.abs(pitch - playerData.getLastPitch());

        float accelYaw = Math.abs(deltaYaw - lastDeltaYaw);
        float accelPitch = Math.abs(deltaPitch - lastDeltaPitch);

        if (accelYaw < minAccel && deltaYaw > minDelta) {
            flag("yaw_accel:" + accelYaw);
        }

        if (accelPitch < minAccel && deltaPitch > minDelta) {
            flag("pitch_accel:" + accelPitch);
        }

        lastDeltaYaw = deltaYaw;
        lastDeltaPitch = deltaPitch;
    }
}
