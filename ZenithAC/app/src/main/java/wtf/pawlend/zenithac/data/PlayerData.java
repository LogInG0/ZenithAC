package wtf.pawlend.zenithac.data;

import com.comphenix.protocol.events.PacketAdapter;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import wtf.pawlend.zenithac.check.Check;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PlayerData {

    private final Player player;
    private long lastAttackTime;
    private float lastYaw, lastPitch;
    private double lastY, deltaY;
    private final List<Double> combatYawDeltas = new ArrayList<>();
    private final List<Double> combatPitchDeltas = new ArrayList<>();
    private final List<PacketAdapter> packetListeners = new ArrayList<>();
    private final List<Check> checks = new ArrayList<>();
    private final HitMissData hitMissData = new HitMissData();


    public PlayerData(Player player) {
        this.player = player;
    }
}
