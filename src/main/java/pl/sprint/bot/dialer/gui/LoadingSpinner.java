package pl.sprint.bot.dialer.gui;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Lightweight animated circular loading indicator rendered with anti-aliased Graphics2D.
 */
public class LoadingSpinner extends JComponent {

    private static final int ARC_EXTENT = 270;
    private static final int STEP_DEGREES = 15;
    private static final int FRAME_DELAY_MS = 33;

    private final int strokeWidth;
    private int angle = 0;
    private final Timer animationTimer;

    public LoadingSpinner() {
        this(18, 2);
    }

    public LoadingSpinner(int size, int strokeWidth) {
        this.strokeWidth = strokeWidth;
        Dimension dim = new Dimension(size, size);
        setPreferredSize(dim);
        setMinimumSize(dim);
        setMaximumSize(dim);
        setOpaque(false);
        setVisible(false);

        animationTimer = new Timer(FRAME_DELAY_MS, e -> {
            angle = (angle - STEP_DEGREES) % 360;
            repaint();
        });
    }

    /**
     * Shows or hides the spinner and starts/stops its animation timer.
     */
    public void setActive(boolean active) {
        if (active) {
            if (!isVisible()) {
                setVisible(true);
            }
            if (!animationTimer.isRunning()) {
                animationTimer.start();
            }
        } else {
            if (animationTimer.isRunning()) {
                animationTimer.stop();
            }
            if (isVisible()) {
                setVisible(false);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int pad = strokeWidth + 1;
            int diameter = Math.min(getWidth(), getHeight()) - pad * 2;
            g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.setColor(ModernTheme.BORDER_COLOR);
            g2.drawOval(pad, pad, diameter, diameter);

            g2.setColor(ModernTheme.PRIMARY_BG);
            g2.drawArc(pad, pad, diameter, diameter, angle, ARC_EXTENT);
        } finally {
            g2.dispose();
        }
    }
}
