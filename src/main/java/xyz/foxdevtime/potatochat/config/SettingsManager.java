// java/xyz/foxdevtime/potatochat/config/SettingsManager.java

package xyz.foxdevtime.potatochat.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.foxdevtime.potatochat.model.Channel;

import java.util.*;

public class SettingsManager {
    private final JavaPlugin plugin;
    private final Map<String, Channel> channels = new LinkedHashMap<>();
    private final Map<String, String> messages = new HashMap<>();

    private boolean newbieChatEnabled;
    private int newbieTicks;
    private List<String> newbieBlockedCommands;

    private boolean autoMessageEnabled;
    private boolean autoMessageRandom;
    private int autoMessageInterval;
    private final List<String> autoMessages = new ArrayList<>();

    public SettingsManager(JavaPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void reload() {
        plugin.reloadConfig();
        load();
    }

    private void load() {
        FileConfiguration config = plugin.getConfig();
        channels.clear();
        messages.clear();
        autoMessages.clear();

        ConfigurationSection channelSection = config.getConfigurationSection("channels");
        if (channelSection != null) {
            for (String key : channelSection.getKeys(false)) {
                channels.put(key, new Channel(
                        key,
                        config.getString("channels." + key + ".format"),
                        config.getInt("channels." + key + ".radius"),
                        config.getString("channels." + key + ".prefix", ""),
                        config.getInt("channels." + key + ".cooldown", 0),
                        config.getString("channels." + key + ".permission", "")
                ));
            }
        }

        ConfigurationSection msgSection = config.getConfigurationSection("messages");
        if (msgSection != null) {
            for (String key : msgSection.getKeys(false)) {
                messages.put(key, msgSection.getString(key));
            }
        }
        messages.putIfAbsent("unit_min", config.getString("time-format.minutes", "min"));
        messages.putIfAbsent("unit_sec", config.getString("time-format.seconds", "sec"));
        messages.putIfAbsent("command-no-perm", "&cYou don't have permission.");
        messages.putIfAbsent("command-usage", "&6[PotatoChat] &fUsage: &e/pchat reload");

        this.newbieChatEnabled = config.getBoolean("newbie-chat.enabled");
        this.newbieTicks = config.getInt("newbie-chat.required-playtime", 600) * 20;
        this.newbieBlockedCommands = config.getStringList("newbie-chat.blocked-commands");

        this.autoMessageEnabled = config.getBoolean("auto-messages.enabled");
        this.autoMessageRandom = config.getBoolean("auto-messages.random");
        this.autoMessageInterval = config.getInt("auto-messages.interval");

        ConfigurationSection autoMsgSection = config.getConfigurationSection("auto-messages.list");
        if (autoMsgSection != null) {
            for (String key : autoMsgSection.getKeys(false)) {
                this.autoMessages.addAll(autoMsgSection.getStringList(key));
            }
        }
    }

    public Collection<Channel> getChannels() {
        return channels.values();
    }

    public String getMessage(String key) {
        return messages.getOrDefault(key, key);
    }

    public boolean isNewbieChatEnabled() {
        return newbieChatEnabled;
    }

    public int getNewbieTicks() {
        return newbieTicks;
    }

    public List<String> getNewbieBlockedCommands() {
        return newbieBlockedCommands;
    }

    public boolean isAutoMessageEnabled() {
        return autoMessageEnabled;
    }

    public boolean isAutoMessageRandom() {
        return autoMessageRandom;
    }

    public int getAutoMessageInterval() {
        return autoMessageInterval;
    }

    public List<String> getAutoMessages() {
        return autoMessages;
    }
}
