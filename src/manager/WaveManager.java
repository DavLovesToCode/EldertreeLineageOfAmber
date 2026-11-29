package manager;

import model.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class WaveManager {
    private final List<Enemy> enemies = new CopyOnWriteArrayList<>();
    private int waveCount = 0;
    private double waveTimer = 30.0;

    public void updateTick(double dt, TreeManager treeManager) {
        waveTimer -= dt;
        if (waveTimer <= 0) {
            spawnBlightWave(treeManager);
            waveTimer = 30.0;
        }

        TreeNode rootNode = treeManager.getRootNode();
        for (Enemy enemy : enemies) {
            TreeNode target = treeManager.searchById(enemy.getTargetNodeId());
            if (target == null) target = rootNode;

            double dist = Math.hypot(target.getX() - enemy.getX(), target.getY() - enemy.getY());
            if (dist > 5.0) {
                enemy.moveToward(target.getX(), target.getY(), dt);
            } else {
                target.takeDamage(enemy.getType().getDps() * dt);
                if (target.getHp() <= 0 && target != rootNode) {
                    treeManager.removeNodeAndDescendants(target);
                    enemies.remove(enemy);
                }
            }
        }
    }

    private void spawnBlightWave(TreeManager treeManager) {
        waveCount++;
        int enemyCount = 2 + waveCount;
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
        waveCount = 0;
        waveTimer = 30.0;
    }

    public List<Enemy> getEnemies() { return enemies; }
    public int getWaveCount() { return waveCount; }
    public double getWaveTimer() { return waveTimer; }
}