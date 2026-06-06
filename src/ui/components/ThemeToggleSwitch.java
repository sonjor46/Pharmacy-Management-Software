package ui.components;

import util.ThemeTransitionAnimator;
import util.UiTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** Pill-style animated light/dark toggle (Dribbble-style sun/moon switch). */
public class ThemeToggleSwitch extends JComponent {

  public interface ToggleListener {
    void onToggleStarted(boolean toDark);
  }

  private static final int WIDTH = 76;
  private static final int HEIGHT = 38;

  private static final Color TRACK_LIGHT = Color.WHITE;
  private static final Color TRACK_DARK = new Color(30, 41, 59);
  private static final Color ACCENT_LIGHT = new Color(245, 158, 11);
  private static final Color ACCENT_DARK = new Color(147, 197, 253);
  private static final Color KNOB_FILL_LIGHT = new Color(255, 251, 235);
  private static final Color KNOB_FILL_DARK = new Color(51, 65, 85);
  private static final Color SHADOW = new Color(0, 0, 0, 35);

  private final Window hostWindow;
  private ToggleListener toggleListener;

  /** 0 = light (knob right), 1 = dark (knob left) */
  private float knobPosition;
  private float displayPosition;
  private Timer slideTimer;
  private boolean enabled = true;

  public ThemeToggleSwitch(Window hostWindow) {
    this.hostWindow = hostWindow;
    knobPosition = UiTheme.isDark() ? 1f : 0f;
    displayPosition = knobPosition;
    setOpaque(false);
    setPreferredSize(new Dimension(WIDTH, HEIGHT));
    setMinimumSize(getPreferredSize());
    setMaximumSize(getPreferredSize());
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    MouseAdapter click = new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e) && isEnabled() && enabled) {
          requestToggle();
        }
      }
    };
    addMouseListener(click);
  }

  public void setToggleListener(ToggleListener listener) {
    this.toggleListener = listener;
  }

  public void setSwitchEnabled(boolean switchEnabled) {
    this.enabled = switchEnabled;
    setEnabled(switchEnabled);
    repaint();
  }

  public void syncFromTheme() {
    float target = UiTheme.isDark() ? 1f : 0f;
    knobPosition = target;
    displayPosition = target;
    repaint();
  }

  public void syncFromThemeAnimated() {
    float target = UiTheme.isDark() ? 1f : 0f;
    animateTo(target, false);
  }

  private void requestToggle() {
    if (ThemeTransitionAnimator.isAnimating()) {
      return;
    }
    boolean toDark = knobPosition < 0.5f;
    setSwitchEnabled(false);
    if (toggleListener != null) {
      toggleListener.onToggleStarted(toDark);
    }
    animateTo(toDark ? 1f : 0f, true);
    UiTheme.Mode mode = toDark ? UiTheme.Mode.DARK : UiTheme.Mode.LIGHT;
    UiTheme.setMode(mode, hostWindow, true);
  }

  private void animateTo(float target, boolean fromUserClick) {
    if (slideTimer != null && slideTimer.isRunning()) {
      slideTimer.stop();
    }
    knobPosition = target;
    final float start = displayPosition;
    final float delta = target - start;
    if (Math.abs(delta) < 0.001f) {
      displayPosition = target;
      repaint();
      return;
    }
    final int frames = fromUserClick ? 22 : 14;
    final int delay = 16;
    final int[] step = {0};
    slideTimer = new Timer(delay, e -> {
      step[0]++;
      float t = Math.min(1f, step[0] / (float) frames);
      t = easeInOutBack(t);
      displayPosition = start + delta * t;
      repaint();
      if (step[0] >= frames) {
        displayPosition = target;
        ((Timer) e.getSource()).stop();
        repaint();
      }
    });
    slideTimer.start();
  }

  private static float easeInOutBack(float t) {
    float c1 = 1.70158f;
    float c2 = c1 * 1.525f;
    return t < 0.5f
        ? (float) (Math.pow(2 * t, 2) * ((c2 + 1) * 2 * t - c2)) / 2f
        : (float) (Math.pow(2 * t - 2, 2) * ((c2 + 1) * (t * 2 - 2) + c2) + 2) / 2f;
  }

  private static float easeInOut(float t) {
    return t < 0.5f ? 2 * t * t : 1 - (float) Math.pow(-2 * t + 2, 2) / 2;
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int w = getWidth();
    int h = getHeight();
    int pad = 2;
    int trackX = pad;
    int trackY = pad;
    int trackW = w - pad * 2;
    int trackH = h - pad * 2;
    float arc = trackH;

    Color trackColor = blend(TRACK_LIGHT, TRACK_DARK, easeInOut(displayPosition));
    g2.setColor(SHADOW);
    g2.fill(new RoundRectangle2D.Float(trackX + 1, trackY + 2, trackW, trackH, arc, arc));
    g2.setColor(trackColor);
    g2.fill(new RoundRectangle2D.Float(trackX, trackY, trackW, trackH, arc, arc));

    int iconY = trackY + trackH / 2;
    int sunX = trackX + trackH / 2;
    int moonX = trackX + trackW - trackH / 2;
    float sunAlpha = 1f - displayPosition;
    float moonAlpha = displayPosition;
    if (sunAlpha > 0.02f) {
      paintSun(g2, sunX, iconY, sunAlpha);
    }
    if (moonAlpha > 0.02f) {
      paintMoon(g2, moonX, iconY, moonAlpha);
    }

    int knobSize = trackH - 6;
    float travel = trackW - knobSize - 8;
    float knobX = trackX + 4 + travel * displayPosition;
    float knobY = trackY + (trackH - knobSize) / 2f;

    Color border = blend(ACCENT_LIGHT, ACCENT_DARK, easeInOut(displayPosition));
    Color fill = blend(KNOB_FILL_LIGHT, KNOB_FILL_DARK, easeInOut(displayPosition));
    g2.setColor(new Color(0, 0, 0, 18));
    g2.fill(new Ellipse2D.Float(knobX + 1, knobY + 2, knobSize, knobSize));
    g2.setColor(fill);
    g2.fill(new Ellipse2D.Float(knobX, knobY, knobSize, knobSize));
    g2.setStroke(new BasicStroke(2.2f));
    g2.setColor(border);
    g2.draw(new Ellipse2D.Float(knobX, knobY, knobSize, knobSize));

    g2.dispose();
  }

  private void paintSun(Graphics2D g2, int cx, int cy, float alpha) {
    int a = (int) (255 * Math.min(1f, alpha));
    g2.setColor(new Color(245, 158, 11, a));
    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    int r = 5;
    for (int i = 0; i < 8; i++) {
      double angle = Math.toRadians(i * 45);
      int x1 = cx + (int) (Math.cos(angle) * (r + 2));
      int y1 = cy + (int) (Math.sin(angle) * (r + 2));
      int x2 = cx + (int) (Math.cos(angle) * (r + 7));
      int y2 = cy + (int) (Math.sin(angle) * (r + 7));
      g2.drawLine(x1, y1, x2, y2);
    }
    g2.fillOval(cx - r, cy - r, r * 2, r * 2);
  }

  private void paintMoon(Graphics2D g2, int cx, int cy, float alpha) {
    int a = (int) (255 * Math.min(1f, alpha));
    g2.setColor(new Color(147, 197, 253, a));
    g2.fillOval(cx - 7, cy - 7, 14, 14);
    g2.setColor(new Color(30, 41, 59, a));
    g2.fillOval(cx - 3, cy - 8, 14, 14);
  }

  private static Color blend(Color a, Color b, float t) {
    t = Math.max(0f, Math.min(1f, t));
    return new Color(
        (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
        (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
        (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t)
    );
  }
}
