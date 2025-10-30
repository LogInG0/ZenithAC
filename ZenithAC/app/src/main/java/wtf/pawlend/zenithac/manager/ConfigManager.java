package wtf.pawlend.zenithac.manager;

import org.bukkit.configuration.file.FileConfiguration;
import wtf.pawlend.zenithac.ZenithAC;

public class ConfigManager {

    private final ZenithAC plugin;
    private FileConfiguration config;

    public ConfigManager(ZenithAC plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        this.config = plugin.getConfig();
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public boolean isCheckEnabled(String checkName) {
        return config.getBoolean("checks." + checkName + ".enabled", true);
    }

    public int getMaxViolations(String checkName) {
        return config.getInt("checks." + checkName + ".max-violations", 10);
    }
}
