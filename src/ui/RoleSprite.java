package ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import model.TreeNode;

public class RoleSprite {

    /**
     * Draws a specialized sprite for child nodes on the TreeCanvas.
     *
     * @param gc          Canvas GraphicsContext
     * @param node        The TreeNode to render
     * @param radius      Base radius calculated in TreeCanvas (15.0 + tier * 3.0)
     * @param timeSeconds Elapsed time in seconds for idle animations
     */
    public static void drawOnCanvas(GraphicsContext gc, TreeNode node, double radius, double timeSeconds) {
        double x = node.getX();
        double y = node.getY();
        Color baseColor = node.getRole().getColor();

        gc.save();
        gc.translate(x, y);

        // Soft ambient aura matching the role's color
        RadialGradient aura = new RadialGradient(
                0, 0, 0, 0, radius * 1.6, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, baseColor.deriveColor(0, 1, 1, 0.45)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(aura);
        gc.fillOval(-radius * 1.6, -radius * 1.6, radius * 3.2, radius * 3.2);

        String roleKey = node.getRole().name().toUpperCase();
        switch (roleKey) {
            case "HARVESTER":
                drawHarvester(gc, radius, timeSeconds);
                break;
            case "PROTECTOR":
                drawProtector(gc, radius, timeSeconds);
                break;
            case "MYSTIC":
                drawMystic(gc, radius, timeSeconds);
                break;
            case "CATALYST":
                drawCatalyst(gc, radius, timeSeconds);
                break;
            case "SENTINEL":
                drawSentinel(gc, radius, timeSeconds);
                break;
            default:
                drawFallback(gc, radius, baseColor);
                break;
        }

        gc.restore();
    }

    // 1. HARVESTER: Botanical leaf pod + golden nectar core + orbiting essence motes
    private static void drawHarvester(GraphicsContext gc, double r, double t) {
        // Outer dark emerald pod
        gc.setFill(Color.web("#065F46"));
        gc.fillOval(-r * 0.95, -r * 0.95, r * 1.9, r * 1.9);

        // Four overlapping leaf petals
        gc.setFill(Color.web("#10B981"));
        for (int i = 0; i < 4; i++) {
            gc.save();
            gc.rotate(i * 90 + 45);
            gc.fillOval(-r * 0.38, -r * 1.05, r * 0.76, r * 1.1);
            gc.restore();
        }

        // Inner bright foliage ring
        gc.setFill(Color.web("#34D399"));
        gc.fillOval(-r * 0.62, -r * 0.62, r * 1.24, r * 1.24);

        // Glowing golden essence seed in the center
        double pulse = 1.0 + 0.1 * Math.sin(t * 4.0);
        gc.setFill(Color.web("#FBBF24"));
        gc.fillOval(-r * 0.34 * pulse, -r * 0.34 * pulse, r * 0.68 * pulse, r * 0.68 * pulse);
        gc.setFill(Color.web("#FEF3C7"));
        gc.fillOval(-r * 0.16, -r * 0.16, r * 0.32, r * 0.32);

        // Orbiting essence motes
        for (int i = 0; i < 3; i++) {
            double angle = t * 2.2 + (i * Math.PI * 2 / 3);
            double mx = Math.cos(angle) * (r * 0.88);
            double my = Math.sin(angle) * (r * 0.88);
            gc.setFill(Color.web("#FDE047"));
            gc.fillOval(mx - 2.2, my - 2.2, 4.4, 4.4);
        }
    }

    // 2. PROTECTOR: Hexagonal armored bastion + pulsing cyan barrier ring
    private static void drawProtector(GraphicsContext gc, double r, double t) {
        // Pulsing energy shield ring
        double shieldPulse = 1.0 + 0.06 * Math.sin(t * 3.0);
        gc.setStroke(Color.rgb(56, 189, 248, 0.7));
        gc.setLineWidth(2.0);
        gc.strokeOval(-r * 1.08 * shieldPulse, -r * 1.08 * shieldPulse,
                      r * 2.16 * shieldPulse, r * 2.16 * shieldPulse);

        // Outer steel-blue hexagon armor
        double[] hx = new double[6];
        double[] hy = new double[6];
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(60 * i - 30);
            hx[i] = Math.cos(angle) * r * 0.96;
            hy[i] = Math.sin(angle) * r * 0.96;
        }
        gc.setFill(Color.web("#1E3A8A"));
        gc.fillPolygon(hx, hy, 6);
        gc.setStroke(Color.web("#60A5FA"));
        gc.setLineWidth(2.0);
        gc.strokePolygon(hx, hy, 6);

        // Inner kite-shield crest
        double[] sx = {0, r * 0.56, r * 0.42, 0, -r * 0.42, -r * 0.56};
        double[] sy = {-r * 0.62, -r * 0.32, r * 0.30, r * 0.68, r * 0.30, -r * 0.32};
        gc.setFill(Color.web("#2563EB"));
        gc.fillPolygon(sx, sy, 6);

        // Central sapphire core
        gc.setFill(Color.web("#93C5FD"));
        gc.fillOval(-r * 0.24, -r * 0.24, r * 0.48, r * 0.48);
    }

    // 3. MYSTIC: Astral violet lotus + rotating starlight healing sigil
    private static void drawMystic(GraphicsContext gc, double r, double t) {
        // Outer twilight aura circle
        gc.setFill(Color.web("#4C1D95"));
        gc.fillOval(-r * 0.92, -r * 0.92, r * 1.84, r * 1.84);

        // 6 Rotating lotus petals
        gc.save();
        gc.rotate(Math.sin(t * 1.5) * 12.0);
        gc.setFill(Color.web("#7C3AED"));
        for (int i = 0; i < 6; i++) {
            gc.save();
            gc.rotate(i * 60);
            gc.fillOval(-r * 0.26, -r * 1.02, r * 0.52, r * 0.95);
            gc.restore();
        }
        gc.restore();

        // Inner lavender ring
        gc.setFill(Color.web("#A855F7"));
        gc.fillOval(-r * 0.58, -r * 0.58, r * 1.16, r * 1.16);

        // Four-point starlight / healing cross core
        double pulse = 1.0 + 0.12 * Math.sin(t * 3.5);
        double outer = r * 0.52 * pulse;
        double inner = r * 0.15 * pulse;
        double[] starX = {0, inner, outer, inner, 0, -inner, -outer, -inner};
        double[] starY = {-outer, -inner, 0, inner, outer, inner, 0, -inner};
        gc.setFill(Color.web("#F3E8FF"));
        gc.fillPolygon(starX, starY, 8);
    }

    // 4. CATALYST: Amber alchemical diamond prism + orbiting resonance nodes
    private static void drawCatalyst(GraphicsContext gc, double r, double t) {
        // Rotating outer alchemical ring
        gc.save();
        gc.rotate(t * 35.0);
        gc.setStroke(Color.web("#F59E0B"));
        gc.setLineWidth(1.8);
        gc.strokeOval(-r * 0.95, -r * 0.95, r * 1.9, r * 1.9);

        // Triangle conduits inside ring
        double[] tx = new double[3];
        double[] ty = new double[3];
        for (int i = 0; i < 3; i++) {
            double a = Math.toRadians(i * 120 - 90);
            tx[i] = Math.cos(a) * r * 0.92;
            ty[i] = Math.sin(a) * r * 0.92;
        }
        gc.setStroke(Color.rgb(251, 191, 36, 0.75));
        gc.strokePolygon(tx, ty, 3);
        gc.restore();

        // Main amber octahedron crystal
        double[] dx = {0, r * 0.74, 0, -r * 0.74};
        double[] dy = {-r * 0.88, 0, r * 0.88, 0};
        gc.setFill(Color.web("#D97706"));
        gc.fillPolygon(dx, dy, 4);

        // Inner bright facet
        double[] ix = {0, r * 0.44, 0, -r * 0.44};
        double[] iy = {-r * 0.54, 0, r * 0.54, 0};
        gc.setFill(Color.web("#FBBF24"));
        gc.fillPolygon(ix, iy, 4);

        // White-hot core spark
        gc.setFill(Color.web("#FFFBEB"));
        gc.fillOval(-r * 0.16, -r * 0.16, r * 0.32, r * 0.32);
    }

    // 5. SENTINEL: Crimson thorn-star turret + targeting ring + ruby eye
    private static void drawSentinel(GraphicsContext gc, double r, double t) {
        // Targeting reticle ring
        gc.setStroke(Color.rgb(239, 68, 68, 0.65));
        gc.setLineWidth(1.5);
        gc.strokeOval(-r * 1.02, -r * 1.02, r * 2.04, r * 2.04);

        // 8-point thorn star blades (slowly rotating)
        gc.save();
        gc.rotate(-t * 25.0);
        int points = 8;
        double[] sx = new double[points * 2];
        double[] sy = new double[points * 2];
        for (int i = 0; i < points * 2; i++) {
            double radiusPoint = (i % 2 == 0) ? r * 1.08 : r * 0.52;
            double angle = Math.toRadians(i * (360.0 / (points * 2)));
            sx[i] = Math.cos(angle) * radiusPoint;
            sy[i] = Math.sin(angle) * radiusPoint;
        }
        gc.setFill(Color.web("#991B1B"));
        gc.fillPolygon(sx, sy, sx.length);
        gc.setStroke(Color.web("#F87171"));
        gc.setLineWidth(1.4);
        gc.strokePolygon(sx, sy, sx.length);
        gc.restore();

        // Inner crimson turret housing
        gc.setFill(Color.web("#DC2626"));
        gc.fillOval(-r * 0.52, -r * 0.52, r * 1.04, r * 1.04);

        // Glowing ruby targeting core
        double pulse = 1.0 + 0.15 * Math.sin(t * 6.0);
        gc.setFill(Color.web("#FCA5A5"));
        gc.fillOval(-r * 0.24 * pulse, -r * 0.24 * pulse, r * 0.48 * pulse, r * 0.48 * pulse);
        gc.setFill(Color.WHITE);
        gc.fillOval(-r * 0.10, -r * 0.10, r * 0.20, r * 0.20);
    }

    private static void drawFallback(GraphicsContext gc, double r, Color color) {
        gc.setFill(color);
        gc.fillOval(-r, -r, r * 2, r * 2);
    }
}