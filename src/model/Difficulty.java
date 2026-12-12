package model;

public enum Difficulty {
    SAPLING(
            "Sapling (Easy)",
            "\u2618",
            "#10b981",
            "Relaxed growth with generous Essence and smaller Blight waves.",
            300.0, 35.0, 0.75, 0.75, 1.25
    ),
    ANCIENT(
            "Ancient (Normal)",
            "\u2694",
            "#3b82f6",
            "Balanced lineage survival. Standard wave timers and enemy strength.",
            200.0, 30.0, 1.00, 1.00, 1.00
    ),
    BLIGHTED(
            "Blighted (Hard)",
            "\u2620",
            "#ef4444",
            "Scarce Essence, rapid assaults, and larger, deadlier Blight waves.",
            150.0, 22.0, 1.35, 1.35, 0.90
    );

    private final String label;
    private final String icon;
    private final String accentHex;
    private final String description;
    private final double startingEssence;
    private final double waveInterval;
    private final double enemyCountMultiplier;
    private final double enemyDamageMultiplier;
    private final double yieldMultiplier;

    Difficulty(String label, String icon, String accentHex, String description,
               double startingEssence, double waveInterval,
               double enemyCountMultiplier, double enemyDamageMultiplier, double yieldMultiplier) {
        this.label = label;
        this.icon = icon;
        this.accentHex = accentHex;
        this.description = description;
        this.startingEssence = startingEssence;
        this.waveInterval = waveInterval;
        this.enemyCountMultiplier = enemyCountMultiplier;
        this.enemyDamageMultiplier = enemyDamageMultiplier;
        this.yieldMultiplier = yieldMultiplier;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
    public String getAccentHex() { return accentHex; }
    public String getDescription() { return description; }
    public double getStartingEssence() { return startingEssence; }
    public double getWaveInterval() { return waveInterval; }
    public double getEnemyCountMultiplier() { return enemyCountMultiplier; }
    public double getEnemyDamageMultiplier() { return enemyDamageMultiplier; }
    public double getYieldMultiplier() { return yieldMultiplier; }
}