package com.rdm.coffeejava.ui.components;

import com.rdm.coffeejava.model.OrderStatus;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Sipariş durumunu gösteren 4 adımlı ilerleme çubuğu. */
public class StatusStepper extends JComponent {
    private OrderStatus status = OrderStatus.RECEIVED;

    public StatusStepper() { setPreferredSize(new Dimension(560, 88)); }

    public void setStatus(OrderStatus s) { status = s; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        OrderStatus[] steps = OrderStatus.values();
        int n = steps.length, w = getWidth();
        float margin = 60, gap = (w - 2 * margin) / (n - 1), cy = 28, r = 17;
        int cur = status.ordinal();

        for (int i = 0; i < n - 1; i++) {
            g2.setColor(i < cur ? Theme.ACCENT : Theme.BORDER);
            g2.setStroke(new BasicStroke(3f));
            g2.draw(new Line2D.Float(margin + gap * i + r, cy, margin + gap * (i + 1) - r, cy));
        }
        g2.setFont(Theme.font(Font.PLAIN, 12.5f));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < n; i++) {
            float x = margin + gap * i;
            Ellipse2D c = new Ellipse2D.Float(x - r, cy - r, 2 * r, 2 * r);
            boolean done = i < cur || status.isFinal();
            if (done) {
                g2.setColor(Theme.ACCENT);
                g2.fill(c);
                Icons.of(Icons.Type.CHECK, 18, Theme.BG).paintIcon(this, g2, (int) (x - 9), (int) (cy - 9));
            } else if (i == cur) {
                g2.setColor(Theme.ACCENT_SOFT);
                g2.fill(c);
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(3f));
                g2.draw(c);
                g2.fill(new Ellipse2D.Float(x - r * 0.42f, cy - r * 0.42f, r * 0.84f, r * 0.84f));
            } else {
                g2.setColor(Theme.SURFACE_2);
                g2.fill(c);
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(c);
            }
            String label = steps[i].label();
            g2.setColor(i <= cur ? Theme.TEXT : Theme.MUTED);
            g2.drawString(label, x - fm.stringWidth(label) / 2f, cy + r + 22);
        }
        g2.dispose();
    }
}
