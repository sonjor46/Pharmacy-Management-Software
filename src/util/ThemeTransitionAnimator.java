package util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;

/**
 * Full-window theme crossfade synced with the Dribbble-style toggle animation.
 */
public final class ThemeTransitionAnimator {

    private static volatile boolean animating;

    private ThemeTransitionAnimator() {}

    public static boolean isAnimating() {
        return animating;
    }

    public static void play(Window window, UiTheme.Mode target, Runnable onComplete) {
        if (!(window instanceof RootPaneContainer rpc)) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }

        animating = true;
        JRootPane root = rpc.getRootPane();
        boolean toDark = target == UiTheme.Mode.DARK;

        Color[] fromPalette = UiTheme.snapshotPalette();
        Color[] toPalette = toDark ? UiTheme.darkPalette() : UiTheme.lightPalette();

        TransitionOverlay overlay = new TransitionOverlay(toDark, progress -> {
            float blendT = toDark ? easeInCubic(progress) : easeOutCubic(progress);
            UiTheme.applyPalette(UiTheme.blendPalettes(fromPalette, toPalette, blendT));
            UiTheme.applyGlobal();
            UiTheme.refreshWindowTree(window);
        });

        root.setGlassPane(overlay);
        overlay.setVisible(true);
        overlay.requestFocus();

        final int frames = 28;
        final int delayMs = 16;
        final int[] frame = {0};

        Timer timer = new Timer(delayMs, e -> {
            frame[0]++;
            float progress = Math.min(1f, frame[0] / (float) frames);
            overlay.setProgress(progress);
            overlay.repaint();

            if (frame[0] >= frames) {
                ((Timer) e.getSource()).stop();
                overlay.setVisible(false);
                root.setGlassPane(new JPanel());
                animating = false;
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
        timer.setCoalesce(true);
        timer.start();
    }

    private static float easeInCubic(float t) {
        return t * t * t;
    }

    private static float easeOutCubic(float t) {
        float u = 1f - t;
        return 1f - u * u * u;
    }

    private static final class TransitionOverlay extends JPanel {

        private final boolean toDark;
        private final java.util.function.Consumer<Float> onProgress;
        private float progress;

        TransitionOverlay(boolean toDark, java.util.function.Consumer<Float> onProgress) {
            this.toDark = toDark;
            this.onProgress = onProgress;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }

        void setProgress(float progress) {
            this.progress = progress;
            onProgress.accept(progress);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                g2.dispose();
                return;
            }

            double maxRadius = Math.hypot(w, h) * 1.2;
            float sweep = toDark ? easeInCubic(progress) : easeOutCubic(progress);
            double radius = sweep * maxRadius;

            paintCrossfade(g2, w, h, progress, toDark);
            if (toDark) {
                paintDarkSweep(g2, w, h, radius * 0.55, progress);
            } else {
                paintLightSweep(g2, w, h, radius * 0.55, progress);
            }
            g2.dispose();
        }

        private void paintDarkSweep(Graphics2D g2, int w, int h, double radius, float t) {
            double cx = w;
            double cy = 0;
            Ellipse2D circle = new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2);
            Area clip = new Area(new Rectangle(0, 0, w, h));
            clip.intersect(new Area(circle));

            int alpha = (int) (235 * Math.min(1f, t * 1.15f));
            g2.setColor(new Color(15, 23, 42, alpha));
            g2.fill(clip);

            if (t > 0.35f) {
                float moonT = (t - 0.35f) / 0.65f;
                int moonAlpha = (int) (180 * easeOutCubic(moonT));
                g2.setColor(new Color(148, 163, 184, moonAlpha));
                int mx = (int) (w - 72 - moonT * 20);
                int my = 36;
                g2.fillOval(mx, my, 28, 28);
                g2.setColor(new Color(15, 23, 42, moonAlpha));
                g2.fillOval(mx + 8, my - 2, 28, 28);
            }
        }

        private void paintLightSweep(Graphics2D g2, int w, int h, double radius, float t) {
            double cx = 0;
            double cy = h;
            Ellipse2D circle = new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2);
            Area clip = new Area(new Rectangle(0, 0, w, h));
            clip.intersect(new Area(circle));

            int alpha = (int) (250 * Math.min(1f, t * 1.1f));
            g2.setColor(new Color(255, 251, 235, alpha));
            g2.fill(clip);

            if (t > 0.3f) {
                float sunT = (t - 0.3f) / 0.7f;
                int sunAlpha = (int) (200 * easeOutCubic(sunT));
                g2.setColor(new Color(251, 191, 36, sunAlpha));
                int sx = 48;
                int sy = h - 56;
                g2.fillOval(sx, sy, 32, 32);
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(new Color(245, 158, 11, sunAlpha / 2));
                for (int i = 0; i < 8; i++) {
                    double angle = Math.toRadians(i * 45 + sunT * 30);
                    int x1 = sx + 16 + (int) (Math.cos(angle) * 22);
                    int y1 = sy + 16 + (int) (Math.sin(angle) * 22);
                    int x2 = sx + 16 + (int) (Math.cos(angle) * 32);
                    int y2 = sy + 16 + (int) (Math.sin(angle) * 32);
                    g2.drawLine(x1, y1, x2, y2);
                }
            }
        }

        private void paintCrossfade(Graphics2D g2, int w, int h, float t, boolean toDark) {
            int alpha = (int) (120 * Math.sin(t * Math.PI));
            if (alpha <= 0) {
                return;
            }
            Color tint = toDark ? new Color(15, 23, 42, alpha) : new Color(255, 251, 235, alpha);
            g2.setColor(tint);
            g2.fillRect(0, 0, w, h);
        }
    }
}
