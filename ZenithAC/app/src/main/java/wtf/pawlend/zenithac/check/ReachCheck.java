package wtf.pawlend.zenithac.check;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers;
import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

public class ReachCheck extends Check {

    private final double maxReach = 3.1;

    public ReachCheck(PlayerData playerData) {
        super(playerData, "Reach", ZenithAC.getInstance().getConfigManager().getMaxViolations("Reach"));
    }

    public void onAttack(Player attacker, Entity victim) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("Reach")) return;
        if (attacker.getGameMode() == GameMode.CREATIVE) return;

        double distance = attacker.getLocation().toVector().distance(victim.getLocation().toVector());

        if (distance > maxReach) {
            flag("dist:" + distance);
        }
    }

    public static class ReachCheckPacketListener extends PacketAdapter {

        private final ReachCheck check;

        public ReachCheckPacketListener(Plugin plugin, ReachCheck check) {
            super(plugin, PacketType.Play.Client.USE_ENTITY);
            this.check = check;
        }

        @Override
        public void onPacketReceiving(PacketEvent event) {
            if (event.getPacket().getEntityUseActions().read(0) != EnumWrappers.EntityUseAction.ATTACK) return;

            Player attacker = event.getPlayer();
            Entity victim = event.getPacket().getEntityModifier(event).read(0);

            if (victim instanceof Player) {
                check.onAttack(attacker, victim);
            }
        }
    }
}
