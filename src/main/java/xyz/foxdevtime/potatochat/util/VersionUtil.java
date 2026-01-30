// java/xyz/foxdevtime/potatochat/util/VersionUtil.java

package xyz.foxdevtime.potatochat.util;

import org.bukkit.Statistic;

public class VersionUtil {
    public static final boolean IS_HEX;
    public static final Statistic PLAY_TIME_STAT;

    static {
        boolean hexSupport = false;
        try {
            net.md_5.bungee.api.ChatColor.class.getDeclaredMethod("of", String.class);
            hexSupport = true;
        } catch (Exception e) {
            hexSupport = false;
        }
        IS_HEX = hexSupport;

        Statistic stat;
        try {
            stat = Statistic.valueOf("PLAY_ONE_MINUTE");
        } catch (IllegalArgumentException e) {
            try {
                stat = Statistic.valueOf("PLAY_ONE_TICK");
            } catch (IllegalArgumentException ex) {
                stat = null;
            }
        }
        PLAY_TIME_STAT = stat;
    }
}
