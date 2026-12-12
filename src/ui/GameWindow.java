package ui;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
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
    private Button pauseBtn;
    private Button speedBtn;

    private TreeNode draggedNode = null;
    private boolean isPaused = false;
    private double speedMultiplier = 1.0;
    private boolean isGameOver = false;
    private boolean isVictory = false;

    private static final double MAX_BRANCH_DISTANCE = 130.0;

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Eldertree: Lineage of Amber");

        BorderPane gameRoot = new BorderPane();
        gameRoot.setStyle("-fx-background-color: #050b14;");

        gameRoot.setTop(createHUD());

        canvas = new TreeCanvas(800, 600, treeManager, waveManager);
        Pane canvasContainer = new Pane(canvas);
        canvasContainer.setStyle("-fx-background-color: #03070d;");
        canvas.widthProperty().bind(canvasContainer.widthProperty());
        canvas.heightProperty().bind(canvasContainer.heightProperty());

        final double[] lastCanvasSize = { 820.0, 650.0 };
        javafx.beans.value.ChangeListener<Number> resizeListener = (obs, oldVal, newVal) -> {
            double newW = canvas.getWidth();
            double newH = canvas.getHeight();
            if (newW > 0 && newH > 0) {
                double dx = (newW - lastCanvasSize[0]) / 2.0;
                double dy = (newH - lastCanvasSize[1]) / 2.0;
                if (Math.abs(dx) > 0.5 || Math.abs(dy) > 0.5) {
                    for (TreeNode n : treeManager.getNodes()) {
                        n.setX(n.getX() + dx);
                        n.setY(n.getY() + dy);
                    }
                    for (model.Enemy enemy : waveManager.getEnemies()) {
                        enemy.setX(enemy.getX() + dx);
                        enemy.setY(enemy.getY() + dy);
                    }
                    for (model.DefenderUnit unit : waveManager.getDefenderUnits()) {
                        unit.setX(unit.getX() + dx);
                        unit.setY(unit.getY() + dy);
                    }
                    lastCanvasSize[0] = newW;
                    lastCanvasSize[1] = newH;
                }
            }
        };
        canvas.widthProperty().addListener(resizeListener);
        canvas.heightProperty().addListener(resizeListener);
        setupCanvasMouseControls();
        gameRoot.setCenter(canvasContainer);

        inspectorPanel = new InspectorPanel(treeManager, this::handleAscension);
        gameRoot.setRight(inspectorPanel);

        AnimationTimer timer = new AnimationTimer() {
            private long lastNano = 0;

            @Override
            public void handle(long now) {
                if (lastNano == 0) {
                    lastNano = now;
                    return;
                }
                double dt = Math.min((now - lastNano) / 1e9, 0.1);
                lastNano = now;

                if (!isGameOver && !isPaused) {
                    double effectiveDt = dt * speedMultiplier;
                    treeManager.updateTick(effectiveDt);
                    waveManager.updateTick(effectiveDt, treeManager);
                    checkGameConditions();
                }

                canvas.render(inspectorPanel.getSelectedNode(), draggedNode, isPaused);
                updateHUD();
            }
        };

        Scene scene = new Scene(new Region(), 1120, 700);

        StartMenuView startMenu = new StartMenuView(selectedDifficulty -> {
            treeManager.setDifficulty(selectedDifficulty);
            waveManager.setDifficulty(selectedDifficulty);
            waveManager.reset();
            inspectorPanel.setSelectedNode(null);

            isPaused = false;
            isGameOver = false;
            isVictory = false;
            scene.setRoot(gameRoot);
            gameRoot.applyCss();
            gameRoot.layout();

            double startX = canvas.getWidth() > 0 ? canvas.getWidth() / 2.0 : 410.0;
            double startY = canvas.getHeight() > 0 ? canvas.getHeight() / 2.0 : 320.0;
            lastCanvasSize[0] = canvas.getWidth() > 0 ? canvas.getWidth() : 820.0;
            lastCanvasSize[1] = canvas.getHeight() > 0 ? canvas.getHeight() : 650.0;
            treeManager.resetTree(startX, startY);

            timer.start();
        });
        
        scene.setRoot(startMenu);
        scene.setOnKeyPressed(e -> {
            if (scene.getRoot() != gameRoot) return;
            if (e.getCode() == KeyCode.P) {
                togglePause();
            } else if (e.getCode() == KeyCode.F || e.getCode() == KeyCode.DIGIT2) {
                toggleSpeed();
            } else if (e.getCode() == KeyCode.R) {
                canvas.resetZoom();
            }
        });
        
        primaryStage.maximizedProperty().addListener((obs, wasMax, isMax) -> {
            double uiZoom = isMax ? 1.25 : 1.0;
            gameRoot.getTop().setStyle(String.format(
                    "-fx-background-color: #0a1322; -fx-border-color: #1e2d4a; -fx-border-width: 0 0 2 0; -fx-font-size: %.1fpx;",
                    13.0 * uiZoom
            ));
            inspectorPanel.setPrefWidth(isMax ? 360 : 300);
            inspectorPanel.setStyle(String.format(
                    "-fx-background-color: #09121f; -fx-border-color: #1a2a40; -fx-border-width: 0 0 0 2; -fx-font-size: %.1fpx;",
                    12.5 * uiZoom
            ));
        });

        primaryStage.setTitle("Eldertree: Lineage of Amber");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void setupCanvasMouseControls() {
        canvas.setOnScroll(e -> {
            double delta = (e.getDeltaY() > 0) ? 0.1 : -0.1;
            canvas.adjustZoom(delta);
        });

        canvas.setOnMousePressed(e -> {
            double worldX = canvas.screenToWorldX(e.getX());
            double worldY = canvas.screenToWorldY(e.getY());

            if (waveManager.damageEnemyAt(worldX, worldY, 50.0)) {
                draggedNode = null;
                return;
            }

            TreeNode clicked = canvas.findNodeAt(worldX, worldY);
            inspectorPanel.setSelectedNode(clicked);

            boolean waveOngoing = !waveManager.getEnemies().isEmpty();
            if (!waveOngoing && clicked != null && clicked != treeManager.getRootNode()) {
                draggedNode = clicked;
                canvas.setCursor(Cursor.CLOSED_HAND);
            } else {
                draggedNode = null;
            }
        });

        canvas.setOnMouseDragged(e -> {
            if (draggedNode != null) {
                if (!waveManager.getEnemies().isEmpty()) {
                    draggedNode = null;
                    canvas.setCursor(Cursor.DEFAULT);
                    return;
                }

                double targetX = canvas.screenToWorldX(e.getX());
                double targetY = canvas.screenToWorldY(e.getY());

                TreeNode parent = treeManager.searchById(draggedNode.getParentId());
                if (parent != null) {
                    double dx = targetX - parent.getX();
                    double dy = targetY - parent.getY();
                    double dist = Math.hypot(dx, dy);
                    if (dist > MAX_BRANCH_DISTANCE) {
                        targetX = parent.getX() + (dx / dist) * MAX_BRANCH_DISTANCE;
                        targetY = parent.getY() + (dy / dist) * MAX_BRANCH_DISTANCE;
                    }
                }

                draggedNode.setX(targetX);
                draggedNode.setY(targetY);
            }
        });

        canvas.setOnMouseReleased(e -> {
            draggedNode = null;
            canvas.setCursor(Cursor.DEFAULT);
        });
    }
    
    private void togglePause() {
        if (isGameOver) return;
        isPaused = !isPaused;
        if (isPaused) {
            pauseBtn.setText("\u25B6 Resume");
            pauseBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;");
        } else {
            pauseBtn.setText("|| Pause");
            pauseBtn.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: #050b14; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;");
        }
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

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        speedBtn = new Button("\u25B6 1x");
        speedBtn.setFocusTraversable(false);
        speedBtn.setStyle("-fx-background-color: #334155; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;");
        speedBtn.setOnAction(e -> toggleSpeed());

        pauseBtn = new Button("|| Pause");
        pauseBtn.setFocusTraversable(false);
        pauseBtn.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: #050b14; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;");
        pauseBtn.setOnAction(e -> togglePause());

        hud.getChildren().addAll(
                essenceLabel, sapLabel, amberLabel, griefLabel,
                coreHpLabel, bloomProgressLabel, waveLabel, spacer, speedBtn, pauseBtn
        );
        return hud;
    }

    private void toggleSpeed() {
        if (isGameOver) return;
        if (speedMultiplier == 1.0) {
            speedMultiplier = 2.0;
            speedBtn.setText("\u25B6\u25B6 2x");
            speedBtn.setStyle("-fx-background-color: #06b6d4; -fx-text-fill: #050b14; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;");
        } else {
            speedMultiplier = 1.0;
            speedBtn.setText("\u25B6 1x");
            speedBtn.setStyle("-fx-background-color: #334155; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;");
        }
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
        inspectorPanel.refreshAscendState();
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
        if (treeManager.ascend(waveManager.getWaveCount(), canvas.getWidth() / 2, canvas.getHeight() / 2)) {
            waveManager.reset();
            isGameOver = false;
            isPaused = false;
            pauseBtn.setText("|| Pause");
            pauseBtn.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: #050b14; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;");
            inspectorPanel.setSelectedNode(null);
        }
    }
}