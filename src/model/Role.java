package model;

import javafx.scene.paint.Color;

public enum Role {
    HARVESTER("Harvester", "🌿", Color.GREENYELLOW),
    PROTECTOR("Protector", "🛡️", Color.DODGERBLUE),
    MYSTIC("Mystic", "🔮", Color.MEDIUMPURPLE),
    CATALYST("Catalyst", "⚡", Color.GOLD),
    SENTINEL("Sentinel", "👁️", Color.CRIMSON);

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