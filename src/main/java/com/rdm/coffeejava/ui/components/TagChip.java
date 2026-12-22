package com.rdm.coffeejava.ui.components;

import com.rdm.coffeejava.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Küçük yuvarlak etiket ("Orta Boy", "Yulaf Sütü"...). */
public class TagChip extends JLabel {
    public TagChip(String text) {
        super(text);
        setFont(Theme.font(Font.PLAIN, 11f));
        setForeground(Theme.TEXT);
        setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D r = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
        g2.setColor(Theme.SURFACE_3);
        g2.fill(r);
        g2.setColor(Theme.BORDER);
        g2.draw(r);
        g2.dispose();
        super.paintComponent(g);
    }
}
