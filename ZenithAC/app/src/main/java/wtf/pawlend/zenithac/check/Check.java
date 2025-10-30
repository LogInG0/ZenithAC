package wtf.pawlend.zenithac.check;

import lombok.Getter;
import org.bukkit.Bukkit;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

@Getter
public abstract class Check {

    protected final PlayerData playerData;
    private final String name;
    private double violationLevel;
    private long lastFlagTime;
    private final int maxViolations;

    public Check(PlayerData playerData, String name, int maxViolations) {
        this.playerData = playerData;
        this.name = name;
        this.maxViolations = maxViolations;
        this.lastFlagTime = System.currentTimeMillis();
    }

    protected void flag(String debugInfo) {
        this.violationLevel++;
        this.lastFlagTime = System.currentTimeMillis();
        ZenithAC.getInstance().getAlertManager().handleViolation(this, debugInfo);

        if (this.violationLevel >= maxViolations) {
            punish();
        }
    }

    protected void punish() {
        Bukkit.getScheduler().runTask(ZenithAC.getInstance(), () -> {
            playerData.getPlayer().kickPlayer("[ZenithAC] Unfair Advantage");
        });
    }

    protected void decay() {
        this.violationLevel = Math.max(0.0, violationLevel - 0.25);
    }

    public void tick() {
        long timeSinceLastFlag = System.currentTimeMillis() - lastFlagTime;
        if (timeSinceLastFlag > 2000) {
            decay();
        }
    }
}
