package model;

public class Enemy {
    private final EnemyType type;
    private double hp;
    private double x;
    private double y;
    private int targetNodeId;

    public Enemy(EnemyType type, double x, double y, int targetNodeId) {
        this.type = type;
        this.hp = type.getMaxHp();
        this.x = x;
        this.y = y;
        this.targetNodeId = targetNodeId;
    }

    public void moveToward(double targetX, double targetY, double dt) {
        double dx = targetX - x;
        double dy = targetY - y;
        double dist = Math.hypot(dx, dy);
        if (dist > 0) {
            x += (dx / dist) * type.getSpeed() * dt * 60.0;
            y += (dy / dist) * type.getSpeed() * dt * 60.0;
        }
    }

    public void takeDamage(double damage) {
        this.hp -= damage;
    }

    public boolean isDead() {
        return hp <= 0;
    }
    
    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public EnemyType getType() { return type; }
    public double getHp() { return hp; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getTargetNodeId() { return targetNodeId; }
}