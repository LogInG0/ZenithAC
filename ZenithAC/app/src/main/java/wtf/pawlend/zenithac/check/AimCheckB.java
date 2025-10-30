package wtf.pawlend.zenithac.check;

import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;
import wtf.pawlend.zenithac.util.StatisticUtil;

import java.util.ArrayList;
import java.util.List;

public class AimCheckB extends Check {

    private final double maxStdDev;

    public AimCheckB(PlayerData playerData) {
        super(playerData, "AimB");
        this.maxStdDev = ZenithAC.getInstance().getConfigManager().getDouble("checks.AimB.max-std-dev", 0.05);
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
}
