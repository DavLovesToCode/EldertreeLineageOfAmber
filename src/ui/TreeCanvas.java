package ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import manager.TreeManager;
import manager.WaveManager;
import model.DefenderUnit;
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

        double elapsedSeconds = System.nanoTime() / 1_000_000_000.0;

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
            boolean isRoot = (node == rootNode);
            double radius = isRoot ? 38.0 : 15.0 + (node.getTier() * 3.0);

            if (isRoot) {
                // Draw the custom Eldertree sprite for the root node
                EldertreeSprite.drawOnCanvas(gc, node.getX(), node.getY(), node.getTier(), elapsedSeconds);
            } else {
                // Draw specialized class sprites (Harvester, Protector, Mystic, Catalyst, Sentinel)
                RoleSprite.drawOnCanvas(gc, node, radius, elapsedSeconds);
            }

            if (node == selectedNode) {
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(3.0);
                gc.strokeOval(node.getX() - radius - 3, node.getY() - radius - 3, radius * 2 + 6, radius * 2 + 6);
            }

            // Health Bar
            double hpPercent = Math.max(0, node.getHp() / node.getMaxHp());
            double barY = isRoot ? node.getY() + 48 : node.getY() + radius + 4;
            gc.setFill(Color.RED);
            gc.fillRect(node.getX() - radius, barY, radius * 2, 4);
            gc.setFill(Color.LIME);
            gc.fillRect(node.getX() - radius, barY, radius * 2 * hpPercent, 4);
        }
	     // Draw Sentinel Defender Units
	        for (DefenderUnit unit : waveManager.getDefenderUnits()) {
	            double ux = unit.getX();
	            double uy = unit.getY();
	
	            gc.setFill(Color.rgb(248, 113, 113, 0.35));
	            gc.fillOval(ux - 9, uy - 9, 18, 18);
	
	            gc.setFill(Color.web("#F97316"));
	            gc.fillPolygon(
	                    new double[]{ux, ux + 6, ux, ux - 6},
	                    new double[]{uy - 7, uy, uy + 7, uy},
	                    4
	            );
	            gc.setFill(Color.web("#FEF08A"));
	            gc.fillOval(ux - 2, uy - 2, 4, 4);
	
	            double hpRatio = Math.max(0, unit.getHp() / unit.getMaxHp());
	            gc.setFill(Color.DARKRED);
	            gc.fillRect(ux - 7, uy + 8, 14, 2.5);
	            gc.setFill(Color.CYAN);
	            gc.fillRect(ux - 7, uy + 8, 14 * hpRatio, 2.5);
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
            double radius = (node == rootNode) ? 38.0 : 15.0 + (node.getTier() * 3.0);
            if (Math.hypot(node.getX() - x, node.getY() - y) <= radius) {
                return node;
            }
        }
        return null;
    }
}