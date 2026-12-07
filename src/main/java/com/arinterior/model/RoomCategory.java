package com.arinterior.model;

/**
 * Model representing an interior room category (e.g., Kitchen, Dining, Living Room).
 */
public class RoomCategory {
    private final String id;
    private final String name;
    private final String tagline;
    private final String iconName;
    private final String accentColor;

    public RoomCategory(String id, String name, String tagline, String iconName, String accentColor) {
        this.id = id;
        this.name = name;
        this.tagline = tagline;
        this.iconName = iconName;
        this.accentColor = accentColor;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTagline() {
        return tagline;
    }

    public String getIconName() {
        return iconName;
    }

    public String getAccentColor() {
        return accentColor;
    }
}
