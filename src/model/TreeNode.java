package model;

public class TreeNode {
    private static int idCounter = 1;

    private final int id;
    private final int parentId;
    private final int generation;
    private Role role;
    private int tier = 1;
    private double hp = 100.0;
    private double maxHp = 100.0;
    private double x;
    private double y;
    
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }

    public TreeNode(int parentId, int generation, Role role, double x, double y) {
        this.id = idCounter++;
        this.parentId = parentId;
        this.generation = generation;
        this.role = role;
        this.x = x;
        this.y = y;
    }

    public static void resetIdCounter() {
        idCounter = 1;
    }

    // Overridden by subclasses (Polymorphism)
    public double getResourceYield() {
        return 0.0;
    }

    public double getHealPower() {
        return 0.0;
    }

    public void evolve() {
        if (tier < 5) {
            tier++;
            maxHp += 50.0;
            hp = maxHp;
        }
    }

    public void takeDamage(double amount) {
        this.hp = Math.max(0, this.hp - amount);
    }

    public void heal(double amount) {
        this.hp = Math.min(this.maxHp, this.hp + amount);
    }

    // Getters & Setters
    public int getId() { return id; }
    public int getParentId() { return parentId; }
    public int getGeneration() { return generation; }
    public Role getRole() { return role; }
    public int getTier() { return tier; }
    public double getHp() { return hp; }
    public void setHp(double hp) { this.hp = hp; }
    public double getMaxHp() { return maxHp; }
    public void setMaxHp(double maxHp) { this.maxHp = maxHp; }
    public double getX() { return x; }
    public double getY() { return y; }
}