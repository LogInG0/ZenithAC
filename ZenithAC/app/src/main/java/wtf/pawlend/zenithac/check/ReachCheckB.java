package wtf.pawlend.zenithac.check;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

public class ReachCheckB extends Check {

    public ReachCheckB(PlayerData playerData) {
        super(playerData, "ReachB");
    }

    public void onAttack(Player attacker, Entity victim) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("ReachB")) return;
        if (attacker.getGameMode() == GameMode.CREATIVE) return;

        Location eye = attacker.getEyeLocation();
        Vector toEntity = victim.getLocation().toVector().subtract(eye.toVector());

        for (double i = 0; i < toEntity.length(); i += 0.1) {
            Location point = eye.clone().add(toEntity.clone().normalize().multiply(i));
            if (point.getBlock().getType().isSolid()) {
                flag("dist:" + i);
                break;
            }
        }
    }
}
