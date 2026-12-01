package model;

import javafx.scene.paint.Color;

public enum Role {
    HARVESTER("Harvester", "\u2618", Color.GREENYELLOW),   // ☘
    PROTECTOR("Protector", "\u25C9", Color.DODGERBLUE),    // ◉
    MYSTIC("Mystic", "\u2726", Color.MEDIUMPURPLE),        // ✦
    CATALYST("Catalyst", "\u26A1", Color.GOLD),            // ⚡
    SENTINEL("Sentinel", "\u2739", Color.CRIMSON);         // ✹

    private final String name;
    private final String icon;
    private final Color color;

    Role(String name, String icon, Color color) {
        this.name = name;
        this.icon = icon;
        this.color = color;
    }

    public String getName() { return name; }
    public String getIcon() { return icon; }
    public Color getColor() { return color; }
}