package ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.*;
import javafx.scene.text.Font;
import manager.TreeManager;
import manager.WaveManager;
import model.Enemy;
import model.TreeNode;

public class TreeCanvas extends Canvas {
    private final TreeManager treeManager;
    private final WaveManager waveManager;

    public TreeCanvas(double width, double height, TreeManager treeManager, WaveManager waveManager) {
        super(width, height);
        this.treeManager = treeManager;
        this.waveManager = waveManager;
    }

    public void render(TreeNode selectedNode) {
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());

        // Draw Parent-Child Links
        gc.setLineWidth(2.0);
        for (TreeNode node : treeManager.getNodes()) {
            if (node.getParentId() != -1) {
                TreeNode parent = treeManager.searchById(node.getParentId());
                if (parent != null) {
                    gc.setStroke(Color.rgb(16, 185, 129, 0.4));
                    gc.strokeLine(parent.getX(), parent.getY(), node.getX(), node.getY());
                }
            }
        }

        // Draw Nodes
        TreeNode rootNode = treeManager.getRootNode();
        for (TreeNode node : treeManager.getNodes()) {
            double radius = (node == rootNode) ? 30.0 : 15.0 + (node.getTier() * 3.0);

            RadialGradient grad = new RadialGradient(0, 0, node.getX(), node.getY(), radius, false, CycleMethod.NO_CYCLE,
                    new Stop(0, node.getRole().getColor()), new Stop(1, Color.TRANSPARENT));
            gc.setFill(grad);
            gc.fillOval(node.getX() - radius * 1.5, node.getY() - radius * 1.5, radius * 3.0, radius * 3.0);

            gc.setFill(node.getRole().getColor());
            gc.fillOval(node.getX() - radius, node.getY() - radius, radius * 2.0, radius * 2.0);

            if (node == selectedNode) {
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(3.0);
                gc.strokeOval(node.getX() - radius - 3, node.getY() - radius - 3, radius * 2 + 6, radius * 2 + 6);
            }

            // Health Bar
            double hpPercent = Math.max(0, node.getHp() / node.getMaxHp());
            gc.setFill(Color.RED);
            gc.fillRect(node.getX() - radius, node.getY() + radius + 4, radius * 2, 4);
            gc.setFill(Color.LIME);
            gc.fillRect(node.getX() - radius, node.getY() + radius + 4, radius * 2 * hpPercent, 4);
        }

        // Draw Enemies
        for (Enemy enemy : waveManager.getEnemies()) {
            gc.setFill(Color.RED);
            gc.fillOval(enemy.getX() - 8, enemy.getY() - 8, 16, 16);
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Segoe UI", 10));
            gc.fillText(enemy.getType().getIcon(), enemy.getX() - 5, enemy.getY() + 4);
        }
    }

    public TreeNode findNodeAt(double x, double y) {
        TreeNode rootNode = treeManager.getRootNode();
        for (TreeNode node : treeManager.getNodes()) {
            double radius = (node == rootNode) ? 30.0 : 15.0 + (node.getTier() * 3.0);
            if (Math.hypot(node.getX() - x, node.getY() - y) <= radius) {
                return node;
            }
        }
        return null;
    }
}