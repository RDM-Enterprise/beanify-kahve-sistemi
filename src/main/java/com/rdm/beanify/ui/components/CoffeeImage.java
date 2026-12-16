package com.rdm.beanify.ui.components;

import com.rdm.beanify.model.MenuItem;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Sıcak arka plan üzerinde çizilmiş ürün görseli. */
public class CoffeeImage extends JComponent {
    private MenuItem item;
    private final int arc;

    public CoffeeImage(MenuItem item, int w, int h, int arc) {
        this.item = item;
        this.arc = arc;
        setPreferredSize(new Dimension(w, h));
        setMinimumSize(new Dimension(w, h));
    }

    public void setItem(MenuItem item) { this.item = item; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int w = getWidth(), h = getHeight();
        Shape bg = new RoundRectangle2D.Float(0, 0, w, h, arc, arc);
        g2.clip(bg);
        g2.setPaint(new GradientPaint(0, 0, new Color(0x5A4030), 0, h, new Color(0x22180F)));
        g2.fill(bg);
        float tableY = h * 0.80f;
        g2.setPaint(new GradientPaint(0, tableY, new Color(0x3E2A1B), 0, h, new Color(0x1A120C)));
        g2.fill(new Rectangle2D.Float(0, tableY, w, h - tableY));
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.5f, h * 0.4f), Math.max(w, h) * 0.7f,
                new float[]{0f, 1f}, new Color[]{new Color(255, 190, 120, 55), new Color(255, 190, 120, 0)}));
        g2.fill(bg);
        if (item != null) CoffeePainter.paint(g2, item, w, h);
        g2.dispose();
    }
}
