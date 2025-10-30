package wtf.pawlend.zenithac.data;

import com.comphenix.protocol.events.PacketAdapter;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PlayerData {

    private final Player player;
    private long lastAttackTime;
    private float lastYaw, lastPitch;
    private final List<Double> combatYawDeltas = new ArrayList<>();
    private final List<Double> combatPitchDeltas = new ArrayList<>();
    private final List<PacketAdapter> packetListeners = new ArrayList<>();

    public PlayerData(Player player) {
        this.player = player;
    }
}
