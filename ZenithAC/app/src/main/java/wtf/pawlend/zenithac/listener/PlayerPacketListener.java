package wtf.pawlend.zenithac.listener;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import wtf.pawlend.zenithac.check.*;
import wtf.pawlend.zenithac.data.PlayerData;

public class PlayerPacketListener extends PacketAdapter {

    private final PlayerData playerData;

    public PlayerPacketListener(Plugin plugin, PlayerData playerData) {
        super(plugin, PacketType.Play.Client.USE_ENTITY, PacketType.Play.Client.POSITION, PacketType.Play.Client.POSITION_LOOK);
        this.playerData = playerData;
    }

    @Override
    public void onPacketReceiving(PacketEvent event) {
        Player player = event.getPlayer();

        if (event.getPacketType() == PacketType.Play.Client.USE_ENTITY) {
            if (event.getPacket().getEntityUseActions().read(0) != EnumWrappers.EntityUseAction.ATTACK) return;

            Entity victim = event.getPacket().getEntityModifier(event).read(0);

            playerData.setLastAttackTime(System.currentTimeMillis());

            for (Check check : playerData.getChecks()) {
                if (check instanceof CriticalsCheckA) ((CriticalsCheckA) check).onAttack(player.isOnGround());
                if (check instanceof CriticalsCheckB) ((CriticalsCheckB) check).onAttack();
                if (check instanceof HitboxCheckA) ((HitboxCheckA) check).onAttack(player, victim);
                if (check instanceof ReachCheck) ((ReachCheck) check).onAttack(player, victim);
                if (check instanceof ReachCheckB) ((ReachCheckB) check).onAttack(player, victim);
                if (check instanceof HitMissCheck) ((HitMissCheck) check).onAttack(player, victim);
            }
        } else if (event.getPacketType() == PacketType.Play.Client.POSITION) {
            double y = event.getPacket().getDoubles().read(1);
            playerData.setDeltaY(y - playerData.getLastY());
            playerData.setLastY(y);
        } else if (event.getPacketType() == PacketType.Play.Client.POSITION_LOOK) {
            float yaw = event.getPacket().getFloat().read(0);
            float pitch = event.getPacket().getFloat().read(1);
            double y = event.getPacket().getDoubles().read(1);

            playerData.setDeltaY(y - playerData.getLastY());
            playerData.setLastY(y);

            for (Check check : playerData.getChecks()) {
                if (check instanceof AimCheckA) ((AimCheckA) check).onRotation(yaw, pitch);
                if (check instanceof AimCheckB) ((AimCheckB) check).onRotation(yaw, pitch);
                if (check instanceof AimCheckC) ((AimCheckC) check).onRotation(yaw, pitch);
                if (check instanceof AimCheckD) ((AimCheckD) check).onRotation(yaw, pitch);
                if (check instanceof AimCheckE) ((AimCheckE) check).onRotation(yaw, pitch);
            }
        }
    }
}
