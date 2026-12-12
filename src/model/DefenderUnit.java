package model;

import java.util.List;

public class DefenderUnit {
    private final int ownerNodeId;
    private double x;
    private double y;
    private double hp;
    private final double maxHp;
    private final double damage;
    private final double speed;
    private double attackCooldown = 0.0;
    private double lifeTime = 12.0;

    public DefenderUnit(int ownerNodeId, double x, double y, int tier) {
        this.ownerNodeId = ownerNodeId;
        this.x = x;
        this.y = y;
        this.maxHp = 40.0 + (tier * 20.0);
        this.hp = this.maxHp;
        this.damage = 12.0 + (tier * 6.0);
        this.speed = 110.0 + (tier * 10.0);
    }

    public void update(double dt, List<Enemy> enemies) {
        lifeTime -= dt;
        if (attackCooldown > 0) {
            attackCooldown -= dt;
        }

        Enemy target = findNearestEnemy(enemies);
        if (target == null) return;

        double dx = target.getX() - x;
        double dy = target.getY() - y;
        double dist = Math.hypot(dx, dy);

        if (dist > 14.0) {
            x += (dx / dist) * speed * dt;
            y += (dy / dist) * speed * dt;
        } else if (attackCooldown <= 0) {
            target.takeDamage(damage);
            this.hp -= 8.0;
            this.attackCooldown = 0.75;
        }
    }

    private Enemy findNearestEnemy(List<Enemy> enemies) {
        Enemy nearest = null;
        double bestDist = Double.MAX_VALUE;
        for (Enemy e : enemies) {
            if (e.isDead()) continue;
            double d = Math.hypot(e.getX() - x, e.getY() - y);
            if (d < bestDist) {
                bestDist = d;
                nearest = e;
            }
        }
        return nearest;
    }

    public boolean isAlive() {
        return hp > 0 && lifeTime > 0;
    }
    
    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public int getOwnerNodeId() { return ownerNodeId; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getHp() { return hp; }
    public double getMaxHp() { return maxHp; }
}