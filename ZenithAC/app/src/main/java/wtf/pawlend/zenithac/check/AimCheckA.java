package wtf.pawlend.zenithac.check;

import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;
import wtf.pawlend.zenithac.util.StatisticUtil;

import java.util.ArrayList;
import java.util.List;

public class AimCheckA extends Check {

    private final double maxDeviation;
    private final double maxJerk;

    public AimCheckA(PlayerData playerData) {
        super(playerData, "AimA");
        this.maxDeviation = ZenithAC.getInstance().getConfigManager().getDouble("checks.AimA.max-deviation", 0.09);
        this.maxJerk = ZenithAC.getInstance().getConfigManager().getDouble("checks.AimA.max-jerk", 0.12);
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
}
