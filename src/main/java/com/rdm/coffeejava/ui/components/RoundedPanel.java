package com.rdm.coffeejava.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Yuvarlak köşeli, isteğe bağlı kenarlıklı panel. */
public class RoundedPanel extends JPanel {
    private Color fill;
    private Color borderColor;
    private final int arc;

    public RoundedPanel(LayoutManager layout, Color fill, int arc) {
        super(layout);
        this.fill = fill;
        this.arc = arc;
        setOpaque(false);
    }

    public void setFill(Color c) { fill = c; repaint(); }
    public void setBorderColor(Color c) { borderColor = c; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D r = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, arc, arc);
        if (fill != null) { g2.setColor(fill); g2.fill(r); }
        if (borderColor != null) { g2.setColor(borderColor); g2.setStroke(new BasicStroke(1.2f)); g2.draw(r); }
        g2.dispose();
        super.paintComponent(g);
    }
}
