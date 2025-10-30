package wtf.pawlend.zenithac.punishments;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;

@Getter
public class Punishment {

    private final PunishmentType type;
    private final ConfigurationSection data;

    public Punishment(PunishmentType type, ConfigurationSection data) {
        this.type = type;
        this.data = data;
    }
}
