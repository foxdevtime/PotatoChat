// java/xyz/foxdevtime/potatochat/service/ChatService.java

package xyz.foxdevtime.potatochat.service;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import xyz.foxdevtime.potatochat.config.SettingsManager;
import xyz.foxdevtime.potatochat.hook.HookManager;
import xyz.foxdevtime.potatochat.model.Channel;
import xyz.foxdevtime.potatochat.util.ColorUtil;
import xyz.foxdevtime.potatochat.util.VersionUtil;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatService {
    private final SettingsManager settings;
    private final HookManager hooks;

    private final Set<UUID> verifiedPlayers = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();

    public ChatService(SettingsManager settings, HookManager hooks) {
        this.settings = settings;
        this.hooks = hooks;
    }

    public void clearCooldown(UUID uuid) {
        verifiedPlayers.remove(uuid);
        String uuidStr = uuid.toString();
        cooldowns.keySet().removeIf(key -> key.startsWith(uuidStr));
    }

    public boolean canChat(Player player) {
        if (!settings.isNewbieChatEnabled()) return true;
        if (player.hasPermission("pchat.bypass.newbie")) return true;
        if (VersionUtil.PLAY_TIME_STAT == null) return true;

        if (verifiedPlayers.contains(player.getUniqueId())) return true;

        int ticksPlayed = player.getStatistic(VersionUtil.PLAY_TIME_STAT);
        if (ticksPlayed < settings.getNewbieTicks()) {
            sendNewbieMessage(player, ticksPlayed);
            return false;
        } else {
            verifiedPlayers.add(player.getUniqueId());
            return true;
        }
    }

    private void sendNewbieMessage(Player player, int currentTicks) {
        int ticksLeft = settings.getNewbieTicks() - currentTicks;
        int secondsLeft = ticksLeft / 20;

        int mins = secondsLeft / 60;
        int secs = secondsLeft % 60;

        String msg = settings.getMessage("newbie-chat")
                .replace("{left_min}", String.valueOf(mins))
                .replace("{min_unit}", settings.getMessage("unit_min"))
                .replace("{left_sec}", String.valueOf(secs))
                .replace("{sec_unit}", settings.getMessage("unit_sec"));

        player.sendMessage(ColorUtil.colorize(msg));
    }

    public void processChat(AsyncPlayerChatEvent event) {
        Player sender = event.getPlayer();
        String message = event.getMessage();
        Channel activeChannel = null;

        for (Channel channel : settings.getChannels()) {
            String prefix = channel.getPrefix();
            if (!prefix.isEmpty() && message.startsWith(prefix)) {
                activeChannel = channel;
                break;
            }
        }

        if (activeChannel == null) {
            for (Channel channel : settings.getChannels()) {
                if (channel.getPrefix().isEmpty()) {
                    activeChannel = channel;
                    break;
                }
            }
        }

        if (activeChannel == null) return;

        if (!activeChannel.getPermission().isEmpty() && !sender.hasPermission(activeChannel.getPermission())) {
            event.setCancelled(true);
            sender.sendMessage(ColorUtil.colorize(settings.getMessage("no-permission")));
            return;
        }

        if (!checkCooldown(sender, activeChannel)) {
            event.setCancelled(true);
            return;
        }

        String finalMessage = message;
        if (!activeChannel.getPrefix().isEmpty()) {
            finalMessage = message.substring(activeChannel.getPrefix().length()).trim();
        }

        if (finalMessage.isEmpty()) {
            event.setCancelled(true);
            return;
        }

        finalMessage = colorizeMessage(sender, finalMessage);
        event.setMessage(finalMessage);

        applyFormat(event, sender, activeChannel);
        filterRecipients(event, sender, activeChannel);
    }

    private boolean checkCooldown(Player player, Channel channel) {
        if (channel.getCooldown() <= 0) return true;
        if (player.hasPermission("pchat.bypass.cooldown")) return true;

        String key = player.getUniqueId().toString() + ":" + channel.getId();
        long now = System.currentTimeMillis();
        long lastTime = cooldowns.getOrDefault(key, 0L);
        long cooldownMillis = channel.getCooldown() * 1000L;

        if (now - lastTime < cooldownMillis) {
            long timeLeft = (cooldownMillis - (now - lastTime)) / 1000 + 1;
            String msg = settings.getMessage("cooldown")
                    .replace("{time}", String.valueOf(timeLeft))
                    .replace("{unit}", settings.getMessage("unit_sec"));
            player.sendMessage(ColorUtil.colorize(msg));
            return false;
        }

        cooldowns.put(key, now);
        return true;
    }

    private String colorizeMessage(Player player, String message) {
        if (player.hasPermission("pchat.rgb")) {
            return ColorUtil.colorize(message);
        } else if (player.hasPermission("pchat.color")) {
            return ChatColor.translateAlternateColorCodes('&', message);
        }
        return message;
    }

    private void applyFormat(AsyncPlayerChatEvent event, Player player, Channel channel) {
        String format = channel.getFormat();

        format = format.replace("{prefix}", hooks.getPrefix(player));
        format = format.replace("{suffix}", hooks.getSuffix(player));
        format = hooks.setPlaceholders(player, format);
        format = ColorUtil.colorize(format);

        format = format.replace("{player}", "%1$s");
        format = format.replace("{message}", "%2$s");

        event.setFormat(format);
    }

    private void filterRecipients(AsyncPlayerChatEvent event, Player sender, Channel channel) {
        if (channel.getRadiusSquared() < 0) return;

        Location loc = sender.getLocation();
        UUID worldUID = sender.getWorld().getUID();
        double radiusSq = channel.getRadiusSquared();
        Set<Player> recipients = event.getRecipients();

        Iterator<Player> it = recipients.iterator();
        while (it.hasNext()) {
            Player recipient = it.next();
            if (recipient == sender) continue;

            if (!recipient.getWorld().getUID().equals(worldUID) ||
                    loc.distanceSquared(recipient.getLocation()) > radiusSq) {
                it.remove();
            }
        }
    }
}
