package ui;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import manager.TreeManager;
import manager.WaveManager;
import model.Role;
import model.TreeNode;

public class GameWindow {
    private final TreeManager treeManager = new TreeManager();
    private final WaveManager waveManager = new WaveManager();

    private TreeCanvas canvas;
    private InspectorPanel inspectorPanel;
    private Label essenceLabel, sapLabel, amberLabel, griefLabel, bloomProgressLabel, coreHpLabel, waveLabel;

    private boolean isGameOver = false;
    private boolean isVictory = false;

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Eldertree: Lineage of Amber");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #050b14;");

        root.setTop(createHUD());

        canvas = new TreeCanvas(800, 600, treeManager, waveManager);
        Pane canvasContainer = new Pane(canvas);
        canvasContainer.setStyle("-fx-background-color: #03070d;");
        canvas.widthProperty().bind(canvasContainer.widthProperty());
        canvas.heightProperty().bind(canvasContainer.heightProperty());

        canvas.setOnMouseClicked(e -> {
            if (!waveManager.damageEnemyAt(e.getX(), e.getY(), 50.0)) {
                TreeNode clicked = canvas.findNodeAt(e.getX(), e.getY());
                inspectorPanel.setSelectedNode(clicked);
            }
        });
        root.setCenter(canvasContainer);

        inspectorPanel = new InspectorPanel(treeManager, this::handleAscension);
        root.setRight(inspectorPanel);

        AnimationTimer timer = new AnimationTimer() {
            private long lastNano = 0;

            @Override
            public void handle(long now) {
                if (lastNano == 0) {
                    lastNano = now;
                    return;
                }
                double dt = (now - lastNano) / 1e9;
                lastNano = now;

                if (!isGameOver) {
                    treeManager.updateTick(dt);
                    waveManager.updateTick(dt, treeManager);
                    checkGameConditions();
                    canvas.render(inspectorPanel.getSelectedNode());
                    updateHUD();
                }
            }
        };
        timer.start();

        Scene scene = new Scene(root, 1120, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createHUD() {
        HBox hud = new HBox(15);
        hud.setPadding(new Insets(12));
        hud.setAlignment(Pos.CENTER_LEFT);
        hud.setStyle("-fx-background-color: #0a1322; -fx-border-color: #1e2d4a; -fx-border-width: 0 0 2 0;");

        essenceLabel = createHudLabel("\u2600 Essence: 200", Color.GOLD);
        sapLabel = createHudLabel("\u25C8 Sap: 0", Color.LIMEGREEN);
        amberLabel = createHudLabel("\u25C6 Amber: 0", Color.ORANGE);
        griefLabel = createHudLabel("\u2620 Grief: 0/35", Color.INDIANRED);
        coreHpLabel = createHudLabel("\u2665 Core: 1000/1000", Color.RED);
        bloomProgressLabel = createHudLabel("\u273F Bloom: 0%", Color.CYAN);
        waveLabel = createHudLabel("\u2694 Wave in: 30s", Color.LIGHTSKYBLUE);

        hud.getChildren().addAll(essenceLabel, sapLabel, amberLabel, griefLabel, coreHpLabel, bloomProgressLabel, waveLabel);
        return hud;
    }
    
    private Label createHudLabel(String text, Color color) {
        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        label.setTextFill(color);
        return label;
    }
    
    private void updateHUD() {
        TreeNode root = treeManager.getRootNode();
        essenceLabel.setText(String.format("\u2600 Essence: %.0f", treeManager.getSolarEssence()));
        sapLabel.setText(String.format("\u25C8 Sap: %.0f", treeManager.getConcentratedSap()));
        amberLabel.setText(String.format("\u25C6 Amber: %.0f", treeManager.getAncientAmber()));
        griefLabel.setText(String.format("\u2620 Grief: %d/35 %s", treeManager.getGriefPoints(),
                treeManager.getNecroticShockTimer() > 0 ? "(SHOCK!)" : ""));
        coreHpLabel.setText(String.format("\u2665 Core: %.0f/%.0f", root.getHp(), root.getMaxHp()));
        double progress = Math.min(100.0, (treeManager.getTotalEnergyAccumulated() / 1000000.0) * 100.0);
        bloomProgressLabel.setText(String.format("\u273F Bloom: %.1f%%", progress));
        waveLabel.setText(String.format("\u2694 Wave %d in: %.0fs", waveManager.getWaveCount() + 1, waveManager.getWaveTimer()));
    }
    
    private void checkGameConditions() {
        if (treeManager.getGriefPoints() >= 35) {
            triggerGameOver("The lineage has been butchered; the Eldertree dies childless. (Generational Collapse)");
        } else if (treeManager.getRootNode().getHp() <= 0) {
            triggerGameOver("The corruption has reached the heart. The Eldertree withers into ash. (Root Core Corruption)");
        } else if (treeManager.getNodes().size() == 1
                && treeManager.getSolarEssence() < 100.0
                && treeManager.searchByRole(Role.HARVESTER).isEmpty()) {
            triggerGameOver("The canopy is barren. Alone and cold, the Eldertree fades into eternal sleep. (Canopy Extinction)");
        }

        if (!isVictory) {
            int maxGen = treeManager.getNodes().stream().mapToInt(TreeNode::getGeneration).max().orElse(0);
            boolean hasParagon = treeManager.getNodes().stream().anyMatch(n -> n.getTier() == 5);
            if (maxGen >= 10 && treeManager.getTotalEnergyAccumulated() >= 1000000.0 && hasParagon) {
                isVictory = true;
                treeManager.addAncientAmber(50.0);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("THE GREAT BLOOM ACHIEVED!");
                alert.setHeaderText("Victory! Your Lineage Reaches Perfection!");
                alert.setContentText("You reached Generation 10, accumulated over 1,000,000 Energy, and cultivated an Ancient Paragon. Earned +50 Ancient Amber!");
                alert.show();
            }
        }
    }

    private void triggerGameOver(String reason) {
        isGameOver = true;
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("GAME OVER");
        alert.setHeaderText("The Lineage Has Fallen");
        alert.setContentText(reason);
        alert.show();
    }

    private void handleAscension() {
        treeManager.ascend(waveManager.getWaveCount(), canvas.getWidth() / 2, canvas.getHeight() / 2);
        waveManager.reset();
        isGameOver = false;
        inspectorPanel.setSelectedNode(null);
    }
}