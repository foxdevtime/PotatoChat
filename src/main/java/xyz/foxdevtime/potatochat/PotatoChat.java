// src/main/java/xyz/foxdevtime/potatochat/PotatoChat.java

package xyz.foxdevtime.potatochat;

import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.foxdevtime.potatochat.command.PChatCommand;
import xyz.foxdevtime.potatochat.config.SettingsManager;
import xyz.foxdevtime.potatochat.hook.HookManager;
import xyz.foxdevtime.potatochat.listener.ChatListener;
import xyz.foxdevtime.potatochat.listener.CommandListener;
import xyz.foxdevtime.potatochat.service.ChatService;
import xyz.foxdevtime.potatochat.task.AutoMessageTask;
import xyz.foxdevtime.potatochat.util.ColorUtil;

public class PotatoChat extends JavaPlugin {
    private SettingsManager settingsManager;
    private HookManager hookManager;
    private ChatService chatService;
    private AutoMessageTask autoMessageTask;

    @Override
    public void onEnable() {
        long startTime = System.currentTimeMillis();
        loadPlugin(startTime);
    }

    public void loadPlugin(long startTime) {
        saveDefaultConfig();
        reloadConfig();

        this.settingsManager = new SettingsManager(this);
        this.hookManager = new HookManager();
        this.hookManager.init();
        this.chatService = new ChatService(settingsManager, hookManager);

        getServer().getPluginManager().registerEvents(new ChatListener(chatService), this);
        getServer().getPluginManager().registerEvents(new CommandListener(settingsManager), this);
        getCommand("pchat").setExecutor(new PChatCommand(this, settingsManager));

        startAutoMessage();
        printLogo(startTime);
    }

    public void reload() {
        settingsManager.reload();
        if (autoMessageTask != null && !autoMessageTask.isCancelled()) {
            autoMessageTask.cancel();
        }
        startAutoMessage();
    }

    private void startAutoMessage() {
        if (settingsManager.isAutoMessageEnabled() && !settingsManager.getAutoMessages().isEmpty()) {
            autoMessageTask = new AutoMessageTask(settingsManager);
            autoMessageTask.runTaskTimerAsynchronously(this, 20L, settingsManager.getAutoMessageInterval() * 20L);
        }
    }

    private void printLogo(long startTimes) {
        ConsoleCommandSender console = Bukkit.getConsoleSender();
        String version = getDescription().getVersion();
        boolean vault = Bukkit.getPluginManager().isPluginEnabled("Vault");
        boolean papi = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");
        long took = System.currentTimeMillis() - startTimes;
        String[] logo = {
                "",
                "&6______     _        _      &e  _____ _           _   ",
                "&6| ___ \\   | |      | |    &e  /  __ \\ |         | |  ",
                "&6| |_/ /__ | |_ __ _| |_ ___ &e| /  \\/ |__   __ _| |_ ",
                "&6|  __/ _ \\| __/ _` | __/ _ \\&e| |   | '_ \\ / _` | __|",
                "&6| | | (_) | || (_| | || (_) &e| \\__/\\ | | | (_| | |_ ",
                "&6\\_|  \\___/ \\__\\__,_|\\__\\___/ &e\\____/_| |_|\\__,_|\\__|",
                "",
                " &fVersion: &a" + version,
                " &fRunning on: &b" + Bukkit.getName() + " " + Bukkit.getVersion(),
                " &fHooks: " + (vault ? "&aVault&r " : "&mVault&r ") + (papi ? "&aPAPI" : "&mPAPI"),
                " &fStatus: &aSuccessfully enabled &7(took " + took + "ms)",
                ""
        };

        for (String line : logo) {
            console.sendMessage(ColorUtil.colorize(line));
        }
    }
}
