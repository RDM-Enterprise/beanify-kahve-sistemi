package com.rdm.coffeejava.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Locale;

/**
 * Tüm arayüz ikonlarını {@code src/main/resources/images/icons/} klasöründeki PNG/JPG
 * dosyalarından yükler; Java kodu içinde vektörel ikon çizimi yapılmaz.
 * <p>
 * İkonları güncellemek için {@code images/icons/<isim>.png} dosyasını değiştirmeniz,
 * yeni bir ikon kullanmak için ise {@link #fromFile(String, int)} metodunu çağırmanız yeterlidir.
 */
public final class Icons {
    public enum Type {
        CUP, CLOCK, USER, BARISTA, GEAR, LOGOUT, BELL, SEARCH, TRASH, EDIT,
        PIN, CART, CARD, CASH, QR, BACK, CLOSE, CHECK, ARROW, STAR, MAIL, LOCK, PHONE;

        public String fileName() { return name().toLowerCase(Locale.ROOT) + ".png"; }
    }

    private Icons() {}

    public static Icon of(Type type, int size, Color color) {
        return new FileIcon(type.fileName(), size, color);
    }

    /** {@code images/icons/} altındaki herhangi bir PNG/JPG ikon dosyasını yükler. */
    public static Icon fromFile(String fileName, int size) {
        return new FileIcon(fileName, size, null);
    }

    public static Icon fromFile(String fileName, int size, Color tint) {
        return new FileIcon(fileName, size, tint);
    }

    private record FileIcon(String fileName, int size, Color tint) implements Icon {
        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            double scale = ImageAssets.deviceScale(g2);
            int px = Math.max(1, (int) Math.round(size * scale));
            BufferedImage img = ImageAssets.icon(fileName, px, tint);
            if (img != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(img, x, y, size, size, null);
            }
            g2.dispose();
        }
    }
}
