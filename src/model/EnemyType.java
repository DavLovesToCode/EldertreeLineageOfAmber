package model;

public enum EnemyType {
    SPORE("Blight Spore", "\u2609", 30.0, 4.0, 0.8),          // ☉
    PARASITE("Decay Parasite", "\u25B2", 60.0, 2.0, 0.5),     // ▲
    MOLD("Corruption Mold", "\u2601", 120.0, 5.0, 0.3),       // ☁
    WEAVER("Rot Weaver", "\u2736", 90.0, 8.0, 0.6),           // ✶
    SOVEREIGN("Void Sovereign", "\u2623", 500.0, 15.0, 0.2);  // ☣

    private final String name;
    private final String icon;
    private final double maxHp;
    private final double dps;
    private final double speed;

    EnemyType(String name, String icon, double maxHp, double dps, double speed) {
        this.name = name;
        this.icon = icon;
        this.maxHp = maxHp;
        this.dps = dps;
        this.speed = speed;
    }

    public String getName() { return name; }
    public String getIcon() { return icon; }
    public double getMaxHp() { return maxHp; }
    public double getDps() { return dps; }
    public double getSpeed() { return speed; }
}