package com.rdm.coffeejava.ui.components;

import com.rdm.coffeejava.ui.ImageAssets;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/** {@code src/main/resources/images/brand/logo.png} dosyasından marka logosunu gösterir. */
public class LogoView extends JComponent {
    private static final String LOGO_PATH = "brand/logo.png";

    public LogoView(int size) {
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    @Override
    protected void paintComponent(Graphics g) {
        int s = Math.min(getWidth(), getHeight());
        if (s <= 0) return;
        BufferedImage raw = ImageAssets.load(LOGO_PATH);
        if (raw == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        double scale = ImageAssets.deviceScale(g2);
        int ps = Math.max(1, (int) Math.round(s * scale));
        int arc = (int) Math.round(ps * 0.28);
        BufferedImage img = ImageAssets.coverRounded("brand:logo", raw, ps, ps, arc, false);
        if (img != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(img, (getWidth() - s) / 2, (getHeight() - s) / 2, s, s, null);
        }
        g2.dispose();
    }
}
