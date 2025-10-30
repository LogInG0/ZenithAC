package wtf.pawlend.zenithac.check;

import lombok.Getter;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;
import wtf.pawlend.zenithac.punishments.Punishment;

@Getter
public abstract class Check {

    protected final PlayerData playerData;
    private final String name;
    private int violationLevel;
    private long lastFlagTime;

    public Check(PlayerData playerData, String name) {
        this.playerData = playerData;
        this.name = name;
        this.lastFlagTime = System.currentTimeMillis();
    }

    protected void flag(String debugInfo) {
        this.violationLevel++;
        this.lastFlagTime = System.currentTimeMillis();
        ZenithAC.getInstance().getAlertManager().handleViolation(this, debugInfo);

        Punishment punishment = ZenithAC.getInstance().getConfigManager().getPunishment(this.name, this.violationLevel);
        if (punishment != null) {
            punish(punishment);
        }
    }

    protected void punish(Punishment punishment) {
        ZenithAC.getInstance().getPunishmentManager().executePunishment(playerData.getPlayer(), punishment);
        this.violationLevel = 0;
    }

    protected void decay() {
        this.violationLevel = Math.max(0, violationLevel - 1);
    }

    public void tick() {
        long timeSinceLastFlag = System.currentTimeMillis() - lastFlagTime;
        if (timeSinceLastFlag > 2000) {
            decay();
        }
    }
}
