// java/xyz/foxdevtime/potatochat/command/PChatCommand.java

package xyz.foxdevtime.potatochat.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import xyz.foxdevtime.potatochat.PotatoChat;
import xyz.foxdevtime.potatochat.config.SettingsManager;
import xyz.foxdevtime.potatochat.util.ColorUtil;

public class PChatCommand implements CommandExecutor {
    private final PotatoChat plugin;
    private final SettingsManager settings;

    public PChatCommand(PotatoChat plugin, SettingsManager settings) {
        this.plugin = plugin;
        this.settings = settings;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("pchat.admin")) {
            sender.sendMessage(ColorUtil.colorize(settings.getMessage("command-no-perm")));
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            plugin.reload();
            sender.sendMessage(ColorUtil.colorize(settings.getMessage("reload")));
            return true;
        }

        sender.sendMessage(ColorUtil.colorize(settings.getMessage("command-usage")));
        return true;
    }
}
