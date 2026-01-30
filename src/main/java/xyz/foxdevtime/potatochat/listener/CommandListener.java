// java/xyz/foxdevtime/potatochat/listener/CommandListener.java

package xyz.foxdevtime.potatochat.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import xyz.foxdevtime.potatochat.config.SettingsManager;
import xyz.foxdevtime.potatochat.util.ColorUtil;
import xyz.foxdevtime.potatochat.util.VersionUtil;

public class CommandListener implements Listener {
    private final SettingsManager settings;

    public CommandListener(SettingsManager settings) {
        this.settings = settings;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (!settings.isNewbieChatEnabled()) return;
        if (event.getPlayer().hasPermission("pchat.bypass.newbie")) return;

        String message = event.getMessage();
        String command = message.split(" ")[0].toLowerCase();

        boolean blocked = false;
        for (String blockedCmd : settings.getNewbieBlockedCommands()) {
            if (command.equalsIgnoreCase(blockedCmd) || command.startsWith(blockedCmd + " ")) {
                blocked = true;
                break;
            }
        }

        if (blocked) {
            if (VersionUtil.PLAY_TIME_STAT == null) return;

            int ticksPlayed = event.getPlayer().getStatistic(VersionUtil.PLAY_TIME_STAT);
            if (ticksPlayed < settings.getNewbieTicks()) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(ColorUtil.colorize(settings.getMessage("newbie-command")));
            }
        }
    }
}
