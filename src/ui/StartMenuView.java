package ui;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import model.Difficulty;

import java.util.Random;
import java.util.function.Consumer;

public class StartMenuView extends StackPane {
    private final VBox mainMenuBox;
    private final VBox difficultyBox;
    private final AnimationTimer menuAnimator;

    private static final int PARTICLE_COUNT = 38;
    private final double[] px = new double[PARTICLE_COUNT];
    private final double[] py = new double[PARTICLE_COUNT];
    private final double[] pSpeedY = new double[PARTICLE_COUNT];
    private final double[] pSize = new double[PARTICLE_COUNT];
    private final double[] pPhase = new double[PARTICLE_COUNT];
    private final boolean[] pIsAmber = new boolean[PARTICLE_COUNT];

    private double menuZoom = 1.0;
    private static final double MIN_MENU_ZOOM = 0.7;
    private static final double MAX_MENU_ZOOM = 1.8;

    public StartMenuView(Consumer<Difficulty> onStartGame) {
        setStyle("-fx-background-color: #040911;");

        initParticles();

        // Full-screen animated ambient background canvas
        Canvas bgCanvas = new Canvas(1120, 700);
        bgCanvas.widthProperty().bind(widthProperty());
        bgCanvas.heightProperty().bind(heightProperty());

        // Spacious unclipped canvas for the living Eldertree
        Canvas treeCanvas = new Canvas(260, 230);

        mainMenuBox = buildMainMenu(treeCanvas);
        difficultyBox = buildDifficultyMenu(diff -> {
            stopAnimation();
            onStartGame.accept(diff);
        });

        difficultyBox.setVisible(false);
        difficultyBox.setManaged(false);

        // Keep original 1.0 scale by default; zoom only via scroll or +/- keys
        javafx.scene.Group menuWrapper = new javafx.scene.Group(mainMenuBox, difficultyBox);

        Label zoomHint = new Label("Zoom: 100%  (Scroll or +/- to zoom, R to reset)");
        zoomHint.setStyle("-fx-text-fill: rgba(148, 163, 184, 0.75); -fx-font-size: 12px; -fx-font-weight: bold;");
        StackPane.setAlignment(zoomHint, Pos.BOTTOM_LEFT);
        StackPane.setMargin(zoomHint, new Insets(0, 0, 16, 16));

        getChildren().addAll(bgCanvas, menuWrapper, zoomHint);

        // Scroll-wheel / trackpad zoom in and out
        setOnScroll(e -> {
            double delta = (e.getDeltaY() > 0) ? 0.1 : -0.1;
            applyMenuZoom(menuWrapper, zoomHint, menuZoom + delta);
        });

        // Keyboard shortcuts: + / - to zoom, R to reset to 100%
        setFocusTraversable(true);
        setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case R:
                    applyMenuZoom(menuWrapper, zoomHint, 1.0);
                    break;
                case EQUALS:
                case PLUS:
                case ADD:
                    applyMenuZoom(menuWrapper, zoomHint, menuZoom + 0.1);
                    break;
                case MINUS:
                case SUBTRACT:
                    applyMenuZoom(menuWrapper, zoomHint, menuZoom - 0.1);
                    break;
                default:
                    break;
            }
        });

        menuAnimator = new AnimationTimer() {
            private long lastNano = 0;

            @Override
            public void handle(long now) {
                if (lastNano == 0) {
                    lastNano = now;
                    return;
                }
                double dt = Math.min((now - lastNano) / 1e9, 0.1);
                double elapsed = now / 1_000_000_000.0;
                lastNano = now;

                renderBackground(bgCanvas, dt, elapsed);
                if (mainMenuBox.isVisible()) {
                    renderLivingTree(treeCanvas, elapsed);
                }
            }
        };
        menuAnimator.start();
    }

    private void applyMenuZoom(javafx.scene.Group wrapper, Label hint, double targetZoom) {
        menuZoom = Math.max(MIN_MENU_ZOOM, Math.min(MAX_MENU_ZOOM, targetZoom));
        wrapper.setScaleX(menuZoom);
        wrapper.setScaleY(menuZoom);
        hint.setText(String.format("Zoom: %.0f%%  (Scroll or +/- to zoom, R to reset)", menuZoom * 100));
    }
    
    private void initParticles() {
        Random rng = new Random();
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            px[i] = rng.nextDouble() * 1200;
            py[i] = rng.nextDouble() * 800;
            pSpeedY[i] = 10.0 + rng.nextDouble() * 18.0;
            pSize[i] = 1.5 + rng.nextDouble() * 2.5;
            pPhase[i] = rng.nextDouble() * Math.PI * 2;
            pIsAmber[i] = rng.nextDouble() < 0.45;
        }
    }

    private void renderBackground(Canvas canvas, double dt, double elapsed) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        // Deep forest-night radial vignette
        RadialGradient bgGrad = new RadialGradient(
                0, 0, w * 0.5, h * 0.35, Math.max(w, h) * 0.75, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0e2238")),
                new Stop(0.55, Color.web("#07111e")),
                new Stop(1.0, Color.web("#03060c"))
        );
        gc.setFill(bgGrad);
        gc.fillRect(0, 0, w, h);

        // Subtle sacred ring behind center
        double cx = w * 0.5;
        double cy = h * 0.28;
        gc.save();
        gc.setStroke(Color.rgb(52, 211, 153, 0.07));
        gc.setLineWidth(1.2);
        gc.strokeOval(cx - 145, cy - 145, 290, 290);
        gc.setStroke(Color.rgb(251, 191, 36, 0.06));
        gc.setLineDashes(6, 8);
        gc.strokeOval(cx - 185, cy - 185, 370, 370);
        gc.restore();

        // Floating amber & emerald spores
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            py[i] -= pSpeedY[i] * dt;
            px[i] += Math.sin(elapsed * 1.4 + pPhase[i]) * 12.0 * dt;

            if (py[i] < -10) {
                py[i] = h + 10;
                px[i] = (px[i] + 173) % w;
            }

            double alpha = 0.25 + 0.35 * (0.5 + 0.5 * Math.sin(elapsed * 2.2 + pPhase[i]));
            gc.setFill(pIsAmber[i]
                    ? Color.rgb(251, 191, 36, alpha)
                    : Color.rgb(52, 211, 153, alpha));
            gc.fillOval(px[i], py[i], pSize[i], pSize[i]);
        }
    }

    private void renderLivingTree(Canvas treeCanvas, double elapsed) {
        double w = treeCanvas.getWidth();
        double h = treeCanvas.getHeight();
        GraphicsContext gc = treeCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        // Soft ambient aura behind the tree
        RadialGradient aura = new RadialGradient(
                0, 0, w * 0.5, h * 0.55, 110, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(16, 185, 129, 0.22)),
                new Stop(0.6, Color.rgb(245, 158, 11, 0.07)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(aura);
        gc.fillOval(w * 0.5 - 110, h * 0.55 - 110, 220, 220);

        // Draw unclipped Tier 4 Eldertree centered nicely
        EldertreeSprite.drawOnCanvas(gc, w * 0.5, h * 0.60, 4, elapsed);
    }

    private VBox buildMainMenu(Canvas treeCanvas) {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20, 30, 35, 30));

        Label title = new Label("ELDERTREE");
        title.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 48));
        title.setTextFill(Color.web("#34d399"));
        DropShadow titleGlow = new DropShadow();
        titleGlow.setColor(Color.rgb(16, 185, 129, 0.45));
        titleGlow.setRadius(22);
        title.setEffect(titleGlow);

        Label subtitle = new Label("LINEAGE OF AMBER");
        subtitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        subtitle.setTextFill(Color.web("#fbbf24"));

        Label tagline = new Label("Nurture your roots, evolve living branches, and defend the core against the Blight.");
        tagline.setFont(Font.font("Segoe UI", 13.5));
        tagline.setTextFill(Color.web("#94a3b8"));
        tagline.setWrapText(true);
        tagline.setMaxWidth(440);
        tagline.setTextAlignment(TextAlignment.CENTER);
        tagline.setPadding(new Insets(4, 0, 14, 0));

        Button startBtn = createPrimaryButton("\u25B6   Start Game", "#10b981", "#059669", 250);
        startBtn.setOnAction(e -> showDifficultyScreen(true));

        Button quitBtn = createGhostButton("\u2716   Quit", 250);
        quitBtn.setOnAction(e -> {
            stopAnimation();
            Platform.exit();
        });

        VBox buttonGroup = new VBox(12, startBtn, quitBtn);
        buttonGroup.setAlignment(Pos.CENTER);

        box.getChildren().addAll(treeCanvas, title, subtitle, tagline, buttonGroup);
        return box;
    }

    private VBox buildDifficultyMenu(Consumer<Difficulty> onStartGame) {
        VBox box = new VBox(14);
        box.setAlignment(Pos.CENTER);
        box.setMaxHeight(VBox.USE_PREF_SIZE);
        box.setPadding(new Insets(25));
        
        Label header = new Label("SELECT DIFFICULTY");
        header.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 30));
        header.setTextFill(Color.WHITE);

        Label sub = new Label("Choose how harsh the Blight will be on your lineage");
        sub.setFont(Font.font("Segoe UI", 13.5));
        sub.setTextFill(Color.web("#94a3b8"));

        VBox cardsContainer = new VBox(12);
        cardsContainer.setAlignment(Pos.CENTER);
        cardsContainer.setPadding(new Insets(6, 0, 6, 0));

        for (Difficulty diff : Difficulty.values()) {
            cardsContainer.getChildren().add(createDifficultyCard(diff, onStartGame));
        }

        Button backBtn = createGhostButton("\u2190   Back", 210);
        backBtn.setOnAction(e -> showDifficultyScreen(false));

        box.getChildren().addAll(header, sub, cardsContainer, backBtn);
        return box;
    }

    private Button createDifficultyCard(Difficulty diff, Consumer<Difficulty> onStartGame) {
        Label titleLbl = new Label(diff.getIcon() + "  " + diff.getLabel());
        titleLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLbl.setTextFill(Color.web(diff.getAccentHex()));

        Label descLbl = new Label(diff.getDescription());
        descLbl.setFont(Font.font("Segoe UI", 12.5));
        descLbl.setTextFill(Color.web("#cbd5e1"));
        descLbl.setWrapText(true);

        Label statsLbl = new Label(String.format(
                "Essence: %.0f   \u2022   Wave Timer: %.0fs   \u2022   Blight Intensity: %.0f%%",
                diff.getStartingEssence(),
                diff.getWaveInterval(),
                diff.getEnemyDamageMultiplier() * 100
        ));
        statsLbl.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 11.5));
        statsLbl.setTextFill(Color.web("#94a3b8"));

        VBox content = new VBox(4, titleLbl, descLbl, statsLbl);
        content.setAlignment(Pos.CENTER_LEFT);

        Button card = new Button();
        card.setGraphic(content);
        card.setMinSize(500, 94);
        card.setPrefSize(500, 94);
        card.setMaxSize(500, 94);
        card.setAlignment(Pos.CENTER_LEFT);        
        String baseStyle = String.format(
                "-fx-background-color: rgba(11, 22, 40, 0.88); -fx-border-color: %s; -fx-border-width: 1.5; " +
                "-fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 13 18; -fx-cursor: hand;",
                diff.getAccentHex()
        );
        String hoverStyle = String.format(
                "-fx-background-color: rgba(20, 39, 68, 0.96); -fx-border-color: %s; -fx-border-width: 2; " +
                "-fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 13 18; -fx-cursor: hand;",
                diff.getAccentHex()
        );

        card.setStyle(baseStyle);
        card.setOnMouseEntered(e -> card.setStyle(hoverStyle));
        card.setOnMouseExited(e -> card.setStyle(baseStyle));
        card.setOnAction(e -> onStartGame.accept(diff));

        return card;
    }

    private Button createPrimaryButton(String text, String topHex, String bottomHex, double width) {
        Button btn = new Button(text);
        btn.setPrefWidth(width);
        String base = String.format(
                "-fx-background-color: linear-gradient(to bottom, %s, %s); " +
                "-fx-border-color: #6ee7b7; -fx-border-width: 1; -fx-border-radius: 8; " +
                "-fx-background-radius: 8; -fx-text-fill: white; -fx-font-size: 15px; " +
                "-fx-font-weight: bold; -fx-padding: 12 20; -fx-cursor: hand;",
                topHex, bottomHex
        );
        String hover = String.format(
                "-fx-background-color: linear-gradient(to bottom, derive(%s, 12%%), %s); " +
                "-fx-border-color: #a7f3d0; -fx-border-width: 1.5; -fx-border-radius: 8; " +
                "-fx-background-radius: 8; -fx-text-fill: white; -fx-font-size: 15px; " +
                "-fx-font-weight: bold; -fx-padding: 12 20; -fx-cursor: hand;",
                topHex, topHex
        );
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
        return btn;
    }

    private Button createGhostButton(String text, double width) {
        Button btn = new Button(text);
        btn.setPrefWidth(width);
        String base =
                "-fx-background-color: rgba(30, 41, 59, 0.75); -fx-border-color: #475569; " +
                "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8; " +
                "-fx-text-fill: #e2e8f0; -fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-padding: 11 20; -fx-cursor: hand;";
        String hover =
                "-fx-background-color: rgba(51, 65, 85, 0.9); -fx-border-color: #94a3b8; " +
                "-fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8; " +
                "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-padding: 11 20; -fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
        return btn;
    }

    private void showDifficultyScreen(boolean showDifficulty) {
        mainMenuBox.setVisible(!showDifficulty);
        mainMenuBox.setManaged(!showDifficulty);

        difficultyBox.setVisible(showDifficulty);
        difficultyBox.setManaged(showDifficulty);
    }

    public void stopAnimation() {
        menuAnimator.stop();
    }
}