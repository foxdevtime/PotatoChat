// java/xyz/foxdevtime/potatochat/hook/HookManager.java

package xyz.foxdevtime.potatochat.hook;

import me.clip.placeholderapi.PlaceholderAPI;
import net.milkbowl.vault.chat.Chat;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class HookManager {
    private Chat vaultChat = null;
    private boolean papiHooked = false;

    public void init() {
        if (Bukkit.getPluginManager().getPlugin("Vault") != null) {
            RegisteredServiceProvider<Chat> rsp = Bukkit.getServicesManager().getRegistration(Chat.class);
            if (rsp != null) {
                vaultChat = rsp.getProvider();
            }
        }

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            papiHooked = true;
        }
    }

    public String getPrefix(Player player) {
        if (vaultChat == null) return "";
        String prefix = vaultChat.getPlayerPrefix(player);
        return prefix != null ? prefix : "";
    }

    public String getSuffix(Player player) {
        if (vaultChat == null) return "";
        String suffix = vaultChat.getPlayerSuffix(player);
        return suffix != null ? suffix : "";
    }

    public String setPlaceholders(Player player, String text) {
        if (!papiHooked) return text;
        return PlaceholderAPI.setPlaceholders(player, text);
    }
}
