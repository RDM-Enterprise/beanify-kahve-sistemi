package com.rdm.coffeejava.ui.components;

import com.rdm.coffeejava.model.MenuItem;
import com.rdm.coffeejava.ui.ImageAssets;
import com.rdm.coffeejava.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Ürün fotoğrafını {@code src/main/resources/images/coffees/} klasöründeki PNG/JPG
 * kaynak dosyasından yükleyip yuvarlak köşeli olarak gösterir.
 */
public class CoffeeImage extends JComponent {
    private MenuItem item;
    private final int arc;

    public CoffeeImage(MenuItem item, int w, int h, int arc) {
        this.item = item;
        this.arc = arc;
        setPreferredSize(new Dimension(w, h));
        setMinimumSize(new Dimension(w, h));
    }

    public void setItem(MenuItem item) {
        this.item = item;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        BufferedImage raw = ImageAssets.coffee(item);
        if (raw != null) {
            double scale = ImageAssets.deviceScale(g2);
            int pw = Math.max(1, (int) Math.round(w * scale));
            int ph = Math.max(1, (int) Math.round(h * scale));
            int parc = (int) Math.round(arc * scale);
            String key = "coffee:" + (item != null ? item.id() + ":" + item.image() : "default");
            BufferedImage cropped = ImageAssets.coverRounded(key, raw, pw, ph, parc, false);
            if (cropped != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(cropped, 0, 0, w, h, null);
            }
        } else {
            g2.setColor(Theme.SURFACE_2);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
        }
        g2.dispose();
    }
}
