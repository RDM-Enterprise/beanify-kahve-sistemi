package com.rdm.beanify.ui.components;

import com.rdm.beanify.ui.ImageAssets;
import com.rdm.beanify.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * {@code src/main/resources/images/brand/avatar.png} (veya {@code .jpg}) dosyasından
 * yuvarlak kullanıcı profil görselini yükler; dosya silinirse baş harfleri gösterir.
 */
public class Avatar extends JComponent {
    private static final String AVATAR_PATH = "brand/avatar.png";
    private final String initials;

    public Avatar(String initials, int size) {
        this.initials = initials;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    @Override
    protected void paintComponent(Graphics g) {
        int s = Math.min(getWidth(), getHeight());
        if (s <= 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        BufferedImage raw = ImageAssets.load(AVATAR_PATH);
        if (raw != null) {
            double scale = ImageAssets.deviceScale(g2);
            int ps = Math.max(1, (int) Math.round(s * scale));
            BufferedImage img = ImageAssets.coverRounded("brand:avatar", raw, ps, ps, ps, true);
            if (img != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(img, 0, 0, s, s, null);
                g2.dispose();
                return;
            }
        }

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Theme.ACCENT);
        g2.fillOval(0, 0, s, s);
        g2.setFont(Theme.font(Font.BOLD, s * 0.38f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.BG);
        g2.drawString(initials, (s - fm.stringWidth(initials)) / 2f, (s - fm.getHeight()) / 2f + fm.getAscent());
        g2.dispose();
    }
}
