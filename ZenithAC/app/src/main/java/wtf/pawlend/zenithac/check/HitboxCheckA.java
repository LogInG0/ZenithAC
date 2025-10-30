package wtf.pawlend.zenithac.check;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

public class HitboxCheckA extends Check {

    private final double maxAngle;

    public HitboxCheckA(PlayerData playerData) {
        super(playerData, "HitboxA");
        this.maxAngle = ZenithAC.getInstance().getConfigManager().getDouble("checks.HitboxA.max-angle", 0.5);
    }

    public void onAttack(Player attacker, Entity victim) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("HitboxA")) return;

        Vector toEntity = victim.getLocation().toVector().subtract(attacker.getLocation().toVector());
        double angle = toEntity.angle(attacker.getEyeLocation().getDirection());

        if (angle > maxAngle) {
            flag("angle:" + angle);
        }
    }
}
