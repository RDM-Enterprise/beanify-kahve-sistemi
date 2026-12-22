package com.rdm.coffeejava.ui.components;

import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.ui.ImageAssets;
import com.rdm.coffeejava.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Kullanıcının {@code avatar} alanında tanımlı PNG/JPG görselini yuvarlak olarak gösterir;
 * özel görseli olmayan yeni kayıtlı kullanıcılarda baş harflerinden oluşan rozeti çizer.
 */
public class Avatar extends JComponent {
    private String imagePath;
    private String initials;

    public Avatar(User user, int size) {
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
        setUser(user);
    }

    public void setUser(User user) {
        if (user == null) {
            this.imagePath = null;
            this.initials = "?";
        } else {
            this.imagePath = user.avatar();
            this.initials = user.initials();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int s = Math.min(getWidth(), getHeight());
        if (s <= 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (imagePath != null && !imagePath.isBlank()) {
            BufferedImage raw = ImageAssets.load(imagePath);
            if (raw != null) {
                double scale = ImageAssets.deviceScale(g2);
                int ps = Math.max(1, (int) Math.round(s * scale));
                BufferedImage img = ImageAssets.coverRounded("avatar:" + imagePath, raw, ps, ps, ps, true);
                if (img != null) {
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2.drawImage(img, 0, 0, s, s, null);
                    g2.dispose();
                    return;
                }
            }
        }

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, s, s, new Color(0x9A5A22)));
        g2.fillOval(0, 0, s, s);
        g2.setFont(Theme.font(Font.BOLD, s * 0.38f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.BG);
        String txt = initials == null ? "?" : initials;
        g2.drawString(txt, (s - fm.stringWidth(txt)) / 2f, (s - fm.getHeight()) / 2f + fm.getAscent());
        g2.dispose();
    }
}
