package com.rdm.beanify.ui.components;

import com.rdm.beanify.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** Baş harflerden oluşan yuvarlak avatar. */
public class Avatar extends JComponent {
    private final String initials;

    public Avatar(String initials, int size) {
        this.initials = initials;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int s = Math.min(getWidth(), getHeight());
        g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, s, s, new Color(0x9A5A22)));
        g2.fillOval(0, 0, s, s);
        g2.setFont(Theme.font(Font.BOLD, s * 0.38f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.BG);
        g2.drawString(initials, (s - fm.stringWidth(initials)) / 2f, (s - fm.getHeight()) / 2f + fm.getAscent());
        g2.dispose();
    }
}
