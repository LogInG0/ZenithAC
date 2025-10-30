package wtf.pawlend.zenithac.check;

import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

import java.util.ArrayList;
import java.util.List;

public class AimCheckE extends Check {

    private final List<Float> pitchSamples = new ArrayList<>();
    private final int maxPatterns;

    public AimCheckE(PlayerData playerData) {
        super(playerData, "AimE");
        this.maxPatterns = ZenithAC.getInstance().getConfigManager().getInt("checks.AimE.max-patterns", 5);
    }

    public void onRotation(float yaw, float pitch) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("AimE")) return;

        pitchSamples.add(pitch);

        if (pitchSamples.size() == 100) {
            analyze();
            pitchSamples.clear();
        }
    }

    private void analyze() {
        int patterns = 0;
        for (int i = 0; i < pitchSamples.size() - 1; i++) {
            if (Math.abs(pitchSamples.get(i) - pitchSamples.get(i + 1)) < 0.001) {
                patterns++;
            }
        }

        if (patterns > maxPatterns) {
            flag("patterns:" + patterns);
        }
    }
}
