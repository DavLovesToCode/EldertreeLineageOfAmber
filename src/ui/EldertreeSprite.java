package ui;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;

public class EldertreeSprite {

    /**
     * Option A: Use this if your game adds Nodes to a Pane / Group.
     * @param x    Center X coordinate
     * @param y    Center Y coordinate
     * @param tier Upgrade tier (1 = base size, scales up with higher tiers)
     */
    public static Group createNode(double x, double y, int tier) {
        Group root = new Group();

        // 1. Ground shadow
        Ellipse shadow = new Ellipse(0, 44, 42, 12);
        shadow.setFill(Color.rgb(0, 0, 0, 0.35));

        // 2. Trunk & spreading roots
        LinearGradient barkGradient = new LinearGradient(
                0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#3E2723")),
                new Stop(0.5, Color.web("#5D4037")),
                new Stop(1.0, Color.web("#2E1A16"))
        );
        Polygon trunk = new Polygon(
                -34, 44,   // far-left root
                -16, 36,
                -11, -12,  // left upper trunk
                 11, -12,  // right upper trunk
                 16, 36,
                 34, 44,   // far-right root
                 12, 42,
                  0, 46,   // center root
                -12, 42
        );
        trunk.setFill(barkGradient);
        trunk.setStroke(Color.web("#261410"));
        trunk.setStrokeWidth(1.5);

        // 3. Glowing amber sap veins along the trunk
        Polyline leftVein = new Polyline(-18, 40, -7, 24, -4, 10);
        Polyline rightVein = new Polyline(18, 40, 7, 24, 4, 10);
        for (Polyline vein : new Polyline[]{leftVein, rightVein}) {
            vein.setStroke(Color.web("#FFA000"));
            vein.setStrokeWidth(2.2);
            vein.setStrokeLineCap(StrokeLineCap.ROUND);
        }

        // 4. Central Amber Core (diamond crystal)
        Polygon amberCore = new Polygon(
                 0,  4,
                 8, 16,
                 0, 28,
                -8, 16
        );
        amberCore.setFill(new RadialGradient(
                0, 0, 0.5, 0.5, 0.6, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#FFF8E1")),
                new Stop(0.5, Color.web("#FFB300")),
                new Stop(1.0, Color.web("#E65100"))
        ));
        DropShadow amberGlow = new DropShadow(16, Color.web("#FF8F00"));
        amberCore.setEffect(amberGlow);

        // Gentle breathing pulse on the amber core
        Timeline pulse = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(amberCore.scaleXProperty(), 0.95),
                        new KeyValue(amberCore.scaleYProperty(), 0.95),
                        new KeyValue(amberGlow.radiusProperty(), 12)),
                new KeyFrame(Duration.seconds(1.4),
                        new KeyValue(amberCore.scaleXProperty(), 1.12),
                        new KeyValue(amberCore.scaleYProperty(), 1.12),
                        new KeyValue(amberGlow.radiusProperty(), 22))
        );
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();

        // 5. Layered Foliage Canopy (back -> mid -> highlight)
        Circle backCenter = new Circle(0, -34, 42, Color.web("#1B4332"));
        Circle backLeft   = new Circle(-32, -20, 30, Color.web("#1B4332"));
        Circle backRight  = new Circle(32, -20, 30, Color.web("#1B4332"));

        Circle midLeft    = new Circle(-24, -26, 26, Color.web("#2D6A4F"));
        Circle midRight   = new Circle(24, -26, 26, Color.web("#2D6A4F"));
        Circle midCenter  = new Circle(0, -40, 34, Color.web("#40916C"));

        Circle highlightTop   = new Circle(-6, -48, 20, Color.web("#52B788"));
        Circle highlightRight = new Circle(18, -32, 14, Color.web("#74C69D"));

        // 6. Floating Amber Motes
        Circle mote1 = new Circle(-42, -45, 2.5, Color.web("#FFD54F"));
        Circle mote2 = new Circle(40, -38, 2.0, Color.web("#FFB300"));
        Circle mote3 = new Circle(12, -68, 2.5, Color.web("#FFE082"));

        root.getChildren().addAll(
                shadow,
                backCenter, backLeft, backRight,
                trunk, leftVein, rightVein, amberCore,
                midLeft, midRight, midCenter,
                highlightTop, highlightRight,
                mote1, mote2, mote3
        );

        double scale = 1.0 + Math.max(0, tier - 1) * 0.15;
        root.setScaleX(scale);
        root.setScaleY(scale);
        root.setLayoutX(x);
        root.setLayoutY(y);
        return root;
    }

    /**
     * Option B: Use this if your game renders inside an AnimationTimer on a Canvas.
     * @param gc          Canvas GraphicsContext
     * @param x           Center X coordinate
     * @param y           Center Y coordinate
     * @param tier        Upgrade tier (1+)
     * @param timeSeconds Elapsed time in seconds (e.g., System.nanoTime() / 1e9) for animation
     */
    public static void drawOnCanvas(GraphicsContext gc, double x, double y, int tier, double timeSeconds) {
        gc.save();
        gc.translate(x, y);
        double scale = 1.0 + Math.max(0, tier - 1) * 0.15;
        gc.scale(scale, scale);

        // 1. Ground shadow
        gc.setFill(Color.rgb(0, 0, 0, 0.35));
        gc.fillOval(-42, 32, 84, 24);

        // 2. Back canopy
        gc.setFill(Color.web("#1B4332"));
        gc.fillOval(-42, -76, 84, 84);
        gc.fillOval(-62, -50, 60, 60);
        gc.fillOval(2, -50, 60, 60);

        // 3. Trunk & roots
        gc.setFill(Color.web("#4E342E"));
        double[] tx = {-34, -16, -11, 11, 16, 34, 12, 0, -12};
        double[] ty = {44, 36, -12, -12, 36, 44, 42, 46, 42};
        gc.fillPolygon(tx, ty, tx.length);

        // 4. Amber sap veins
        gc.setStroke(Color.web("#FFA000"));
        gc.setLineWidth(2.2);
        gc.strokePolyline(new double[]{-18, -7, -4}, new double[]{40, 24, 10}, 3);
        gc.strokePolyline(new double[]{18, 7, 4}, new double[]{40, 24, 10}, 3);

        // 5. Pulsing Amber Core
        double pulse = 1.0 + 0.12 * Math.sin(timeSeconds * 4.0);
        gc.setFill(Color.rgb(255, 160, 0, 0.35));
        gc.fillOval(-13 * pulse, 16 - 13 * pulse, 26 * pulse, 26 * pulse);

        gc.setFill(Color.web("#FFB300"));
        gc.fillPolygon(
                new double[]{0, 8 * pulse, 0, -8 * pulse},
                new double[]{16 - 12 * pulse, 16, 16 + 12 * pulse, 16},
                4
        );
        gc.setFill(Color.web("#FFF8E1"));
        gc.fillOval(-3, 13, 6, 6);

        // 6. Mid & sunlit canopy layers
        gc.setFill(Color.web("#2D6A4F"));
        gc.fillOval(-50, -52, 52, 52);
        gc.fillOval(-2, -52, 52, 52);

        gc.setFill(Color.web("#40916C"));
        gc.fillOval(-34, -74, 68, 68);

        gc.setFill(Color.web("#52B788"));
        gc.fillOval(-26, -68, 40, 40);

        gc.setFill(Color.web("#74C69D"));
        gc.fillOval(4, -46, 28, 28);

        // 7. Bobbing Amber Motes
        double bob = Math.sin(timeSeconds * 2.5) * 3.0;
        gc.setFill(Color.web("#FFD54F"));
        gc.fillOval(-44, -47 + bob, 5, 5);
        gc.fillOval(38, -40 - bob, 4, 4);
        gc.fillOval(10, -70 + bob, 5, 5);

        gc.restore();
    }
}