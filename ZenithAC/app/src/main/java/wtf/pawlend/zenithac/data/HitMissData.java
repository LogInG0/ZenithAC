package wtf.pawlend.zenithac.data;

import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
public class HitMissData {

    private int totalHits;
    private int totalMisses;
    private final List<Double> hitDistances = new ArrayList<>();
    private final List<Double> missDistances = new ArrayList<>();

    public void recordHit(double distance) {
        totalHits++;
        hitDistances.add(distance);
    }

    public void recordMiss(double distance) {
        totalMisses++;
        missDistances.add(distance);
    }

    public double getHitRatio() {
        if (totalHits + totalMisses == 0) return 0.0;
        return (double) totalHits / (totalHits + totalMisses);
    }

    public int getTotalAttacks() {
        return totalHits + totalMisses;
    }
}
