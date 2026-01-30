// java/xyz/foxdevtime/potatochat/util/ColorUtil.java

package xyz.foxdevtime.potatochat.util;

import org.bukkit.ChatColor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorUtil {
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    public static String colorize(String text) {
        if (text == null) return "";

        if (VersionUtil.IS_HEX) {
            Matcher matcher = HEX_PATTERN.matcher(text);
            StringBuffer buffer = new StringBuffer();
            while (matcher.find()) {
                try {
                    String hexCode = matcher.group(1);
                    net.md_5.bungee.api.ChatColor color = net.md_5.bungee.api.ChatColor.of("#" + hexCode);
                    matcher.appendReplacement(buffer, color.toString());
                } catch (Exception ignored) {
                }
            }
            matcher.appendTail(buffer);
            text = buffer.toString();
        }

        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
