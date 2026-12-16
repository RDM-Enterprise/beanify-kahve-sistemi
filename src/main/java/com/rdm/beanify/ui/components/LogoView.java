package com.rdm.beanify.ui.components;

import com.rdm.beanify.ui.Icons;
import com.rdm.beanify.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** Beanify logosu. */
public class LogoView extends JComponent {
    public LogoView(int size) {
        setPreferredSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int s = Math.min(getWidth(), getHeight());
        g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, s, s, new Color(0x8A4E1C)));
        g2.fillRoundRect(0, 0, s, s, s / 2, s / 2);
        int is = (int) (s * 0.62);
        Icons.of(Icons.Type.CUP, is, Theme.BG).paintIcon(this, g2, (s - is) / 2, (s - is) / 2);
        g2.dispose();
    }
}
