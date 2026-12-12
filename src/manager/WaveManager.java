package manager;

import model.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class WaveManager {
    private final List<Enemy> enemies = new CopyOnWriteArrayList<>();
    private final List<DefenderUnit> defenderUnits = new CopyOnWriteArrayList<>();
    private final Map<Integer, Double> sentinelSpawnTimers = new ConcurrentHashMap<>();

    private Difficulty difficulty = Difficulty.ANCIENT;
    private int waveCount = 0;
    private double waveTimer = difficulty.getWaveInterval();

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = (difficulty != null) ? difficulty : Difficulty.ANCIENT;
        this.waveTimer = this.difficulty.getWaveInterval();
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void updateTick(double dt, TreeManager treeManager) {
        waveTimer -= dt;
        if (waveTimer <= 0) {
            spawnBlightWave(treeManager);
            waveTimer = difficulty.getWaveInterval();
        }

        // 1. Spawn & update Sentinel Defender Units
        updateSentinelUnits(dt, treeManager);

        // 2. Move & attack with Enemies
        TreeNode rootNode = treeManager.getRootNode();
        for (Enemy enemy : enemies) {
            if (enemy.isDead()) {
                enemies.remove(enemy);
                continue;
            }

            TreeNode target = treeManager.searchById(enemy.getTargetNodeId());
            if (target == null) target = rootNode;

            double dist = Math.hypot(target.getX() - enemy.getX(), target.getY() - enemy.getY());
            if (dist > 5.0) {
                enemy.moveToward(target.getX(), target.getY(), dt);
            } else {
                target.takeDamage(enemy.getType().getDps() * difficulty.getEnemyDamageMultiplier() * dt);
                if (target.getHp() <= 0 && target != rootNode) {
                    treeManager.removeNodeAndDescendants(target);
                    enemies.remove(enemy);
                }
            }
        }
    }

    private void updateSentinelUnits(double dt, TreeManager treeManager) {
        if (!enemies.isEmpty()) {
            for (TreeNode node : treeManager.getNodes()) {
                if (node.getRole() != Role.SENTINEL || node.getHp() <= 0) continue;

                int maxUnits = 1 + node.getTier();
                long activeOwned = defenderUnits.stream()
                        .filter(u -> u.getOwnerNodeId() == node.getId())
                        .count();

                if (activeOwned < maxUnits) {
                    double timer = sentinelSpawnTimers.getOrDefault(node.getId(), 0.0) + dt;
                    double spawnInterval = Math.max(1.5, 4.0 - (node.getTier() * 0.4));

                    if (timer >= spawnInterval) {
                        defenderUnits.add(new DefenderUnit(node.getId(), node.getX(), node.getY(), node.getTier()));
                        timer = 0.0;
                    }
                    sentinelSpawnTimers.put(node.getId(), timer);
                }
            }
        }

        for (DefenderUnit unit : defenderUnits) {
            unit.update(dt, enemies);
            if (!unit.isAlive()) {
                defenderUnits.remove(unit);
            }
        }
        enemies.removeIf(Enemy::isDead);
    }

    private void spawnBlightWave(TreeManager treeManager) {
        waveCount++;
        int enemyCount = Math.max(1, (int) Math.round((2 + waveCount) * difficulty.getEnemyCountMultiplier()));
        EnemyType[] types = EnemyType.values();
        EnemyType type = types[Math.min(waveCount % types.length, types.length - 1)];

        TreeNode root = treeManager.getRootNode();
        List<TreeNode> nodes = treeManager.getNodes();

        for (int i = 0; i < enemyCount; i++) {
            double angle = Math.random() * Math.PI * 2;
            double spawnX = root.getX() + Math.cos(angle) * 400.0;
            double spawnY = root.getY() + Math.sin(angle) * 400.0;

            int targetId = root.getId();
            if (!nodes.isEmpty()) {
                targetId = nodes.get((int) (Math.random() * nodes.size())).getId();
            }
            enemies.add(new Enemy(type, spawnX, spawnY, targetId));
        }
    }

    public boolean damageEnemyAt(double x, double y, double damage) {
        for (Enemy enemy : enemies) {
            if (Math.hypot(enemy.getX() - x, enemy.getY() - y) < 15.0) {
                enemy.takeDamage(damage);
                if (enemy.isDead()) {
                    enemies.remove(enemy);
                }
                return true;
            }
        }
        return false;
    }

    public void reset() {
        enemies.clear();
        defenderUnits.clear();
        sentinelSpawnTimers.clear();
        waveCount = 0;
        waveTimer = difficulty.getWaveInterval();
    }

    public List<Enemy> getEnemies() { return enemies; }
    public List<DefenderUnit> getDefenderUnits() { return defenderUnits; }
    public int getWaveCount() { return waveCount; }
    public double getWaveTimer() { return waveTimer; }
}