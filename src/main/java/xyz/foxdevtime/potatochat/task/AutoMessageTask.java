// java/xyz/foxdevtime/potatochat/task/AutoMessageTask.java

package xyz.foxdevtime.potatochat.task;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.foxdevtime.potatochat.config.SettingsManager;
import xyz.foxdevtime.potatochat.util.ColorUtil;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class AutoMessageTask extends BukkitRunnable {
    private final SettingsManager settings;
    private int currentIndex = 0;

    public AutoMessageTask(SettingsManager settings) {
        this.settings = settings;
    }

    @Override
    public void run() {
        List<String> messages = settings.getAutoMessages();
        if (messages.isEmpty()) return;

        String message;
        if (settings.isAutoMessageRandom()) {
            message = messages.get(ThreadLocalRandom.current().nextInt(messages.size()));
        } else {
            message = messages.get(currentIndex);
            currentIndex++;
            if (currentIndex >= messages.size()) {
                currentIndex = 0;
            }
        }

        Bukkit.broadcastMessage(ColorUtil.colorize(message));
    }
}
