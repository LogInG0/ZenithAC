package wtf.pawlend.zenithac.check;

import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

public class ReachCheck extends Check {

    private final double maxReach;

    public ReachCheck(PlayerData playerData) {
        super(playerData, "Reach");
        this.maxReach = ZenithAC.getInstance().getConfigManager().getDouble("checks.Reach.max-reach", 3.1);
    }

    public void onAttack(Player attacker, Entity victim) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("Reach")) return;
        if (attacker.getGameMode() == GameMode.CREATIVE) return;

        double distance = attacker.getLocation().toVector().distance(victim.getLocation().toVector());

        if (distance > maxReach) {
            flag("dist:" + distance);
        }
    }
}
