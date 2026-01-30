// java/xyz/foxdevtime/potatochat/model/Channel.java

package xyz.foxdevtime.potatochat.model;

public class Channel {
    private final String id;
    private final String format;
    private final double radiusSquared;
    private final String prefix;
    private final int cooldown;
    private final String permission;

    public Channel(String id, String format, int radius, String prefix, int cooldown, String permission) {
        this.id = id;
        this.format = format;
        this.radiusSquared = (radius <= 0) ? -1 : (radius * radius);
        this.prefix = prefix;
        this.cooldown = cooldown;
        this.permission = permission;
    }

    public String getId() {
        return id;
    }

    public String getFormat() {
        return format;
    }

    public double getRadiusSquared() {
        return radiusSquared;
    }

    public String getPrefix() {
        return prefix;
    }

    public int getCooldown() {
        return cooldown;
    }

    public String getPermission() {
        return permission;
    }
}
