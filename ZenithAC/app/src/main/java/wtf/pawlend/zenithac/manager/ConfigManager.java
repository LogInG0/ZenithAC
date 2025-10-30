package wtf.pawlend.zenithac.manager;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.punishments.Punishment;
import wtf.pawlend.zenithac.punishments.PunishmentType;

import java.io.File;
import java.util.List;

public class ConfigManager {

    private final ZenithAC plugin;
    private FileConfiguration config;
    private FileConfiguration alertsConfig;
    private FileConfiguration punishmentsConfig;

    public ConfigManager(ZenithAC plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        this.config = plugin.getConfig();
        createAlertsConfig();
        createPunishmentsConfig();
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
        createAlertsConfig();
        createPunishmentsConfig();
    }

    private void createAlertsConfig() {
        File alertsFile = new File(plugin.getDataFolder(), "alerts.yml");
        if (!alertsFile.exists()) {
            plugin.saveResource("alerts.yml", false);
        }
        this.alertsConfig = YamlConfiguration.loadConfiguration(alertsFile);
    }

    private void createPunishmentsConfig() {
        File punishmentsFile = new File(plugin.getDataFolder(), "punishments.yml");
        if (!punishmentsFile.exists()) {
            plugin.saveResource("punishments.yml", false);
        }
        this.punishmentsConfig = YamlConfiguration.loadConfiguration(punishmentsFile);
    }

    public String getAlertMessage() {
        return alertsConfig.getString("alert-message");
    }

    public Punishment getPunishment(String checkName, int vl) {
        String path = "punishments." + checkName + "." + vl;
        if (!punishmentsConfig.contains(path)) {
            path = "punishments.default." + vl;
            if (!punishmentsConfig.contains(path)) {
                return null;
            }
        }

        ConfigurationSection section = punishmentsConfig.getConfigurationSection(path);
        PunishmentType type = PunishmentType.valueOf(section.getString("type"));

        return new Punishment(type, section);
    }

    public boolean isCheckEnabled(String checkName) {
        return config.getBoolean("checks." + checkName + ".enabled", true);
    }

    public double getDouble(String path, double def) {
        return config.getDouble(path, def);
    }

    public int getInt(String path, int def) {
        return config.getInt(path, def);
    }
}
