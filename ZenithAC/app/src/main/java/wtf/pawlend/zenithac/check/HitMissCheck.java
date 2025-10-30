package wtf.pawlend.zenithac.check;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;
import wtf.pawlend.zenithac.util.StatisticUtil;

import java.util.ArrayList;
import java.util.Collections;

public class HitMissCheck extends Check {

    private final double suspiciousHitRatio;
    private final double suspiciousDistanceThreshold;
    private final int minAttacksForAnalysis;
    private final double maxPerfectAccuracyThreshold;

    public HitMissCheck(PlayerData playerData) {
        super(playerData, "HitMiss");
        this.suspiciousHitRatio = ZenithAC.getInstance().getConfigManager().getDouble("checks.HitMiss.suspicious-hit-ratio", 0.95);
        this.suspiciousDistanceThreshold = ZenithAC.getInstance().getConfigManager().getDouble("checks.HitMiss.suspicious-distance-threshold", 3.0);
        this.minAttacksForAnalysis = ZenithAC.getInstance().getConfigManager().getInt("checks.HitMiss.min-attacks-for-analysis", 20);
        this.maxPerfectAccuracyThreshold = ZenithAC.getInstance().getConfigManager().getDouble("checks.HitMiss.max-perfect-accuracy-threshold", 0.98);
    }

    public void onAttack(Player attacker, Entity target) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("HitMiss")) return;

        Location playerEyeLocation = attacker.getEyeLocation();
        double distance = playerEyeLocation.distance(target.getLocation());

        RayTraceResult rayTraceResult = attacker.getWorld().rayTraceEntities(playerEyeLocation, playerEyeLocation.getDirection(), 6.0, 0.5);
        boolean isHit = rayTraceResult != null && rayTraceResult.getHitEntity() != null && rayTraceResult.getHitEntity().equals(target);

        if (isHit) {
            playerData.getHitMissData().recordHit(distance);
        } else {
            playerData.getHitMissData().recordMiss(distance);
        }

        if (playerData.getHitMissData().getTotalAttacks() >= minAttacksForAnalysis) {
            performAnalysis();
        }
    }

    private void performAnalysis() {
        checkSuspiciousHitRatio();
        checkDistanceAnalysis();
        checkPerfectAccuracy();
        checkNoMisses();
        checkUnrealisticPatterns();
    }

    private void checkSuspiciousHitRatio() {
        double hitRatio = playerData.getHitMissData().getHitRatio();
        if (hitRatio >= suspiciousHitRatio) {
            flag("SuspiciousRatio: " + String.format("%.2f", hitRatio));
        }
    }

    private void checkDistanceAnalysis() {
        if (playerData.getHitMissData().getHitDistances().isEmpty()) return;
        double averageHitDistance = StatisticUtil.getAverage(playerData.getHitMissData().getHitDistances());
        if (averageHitDistance >= suspiciousDistanceThreshold) {
            flag("DistanceAnalysis: " + String.format("%.2f", averageHitDistance));
        }
    }

    private void checkPerfectAccuracy() {
        double hitRatio = playerData.getHitMissData().getHitRatio();
        if (hitRatio >= maxPerfectAccuracyThreshold && playerData.getHitMissData().getTotalHits() > 15) {
            flag("PerfectAim: " + String.format("%.2f", hitRatio));
        }
    }

    private void checkNoMisses() {
        int totalAttacks = playerData.getHitMissData().getTotalAttacks();
        int misses = playerData.getHitMissData().getTotalMisses();
        if (totalAttacks > 20 && misses <= 2) {
            flag("NoMisses: " + misses + "/" + totalAttacks);
        }
    }

    private void checkUnrealisticPatterns() {
        if (playerData.getHitMissData().getHitDistances().size() < 15) return;

        ArrayList<Double> sortedDistances = new ArrayList<>(playerData.getHitMissData().getHitDistances());
        Collections.sort(sortedDistances);

        double standardDeviation = StatisticUtil.getStandardDeviation(playerData.getHitMissData().getHitDistances());
        double mean = StatisticUtil.getAverage(playerData.getHitMissData().getHitDistances());

        if (standardDeviation < mean * 0.1 && mean > 2.0) {
            flag("UnrealisticPattern: std=" + String.format("%.2f", standardDeviation) + ", mean=" + String.format("%.2f", mean));
        }
    }
}
