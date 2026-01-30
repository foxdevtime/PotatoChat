// java/xyz/foxdevtime/potatochat/listener/ChatListener.java

package xyz.foxdevtime.potatochat.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import xyz.foxdevtime.potatochat.service.ChatService;

public class ChatListener implements Listener {
    private final ChatService chatService;

    public ChatListener(ChatService chatService) {
        this.chatService = chatService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        if (!chatService.canChat(event.getPlayer())) {
            event.setCancelled(true);
            return;
        }

        chatService.processChat(event);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        chatService.clearCooldown(event.getPlayer().getUniqueId());
    }
}
