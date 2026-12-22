package com.rdm.coffeejava.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

/** Teslimat için temsili QR kodu (siparişe göre deterministik desen). */
public class QrView extends JComponent {
    private static final int N = 25;
    private String payload = "";

    public QrView(int size) { setPreferredSize(new Dimension(size, size)); }

    public void setPayload(String p) { payload = p; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int s = Math.min(getWidth(), getHeight());
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Float(0, 0, s, s, 12, 12));
        float m = (s - 16f) / N;
        g2.translate(8, 8);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        Random rnd = new Random(payload.hashCode());
        g2.setColor(new Color(0x1C1511));
        for (int y = 0; y < N; y++)
            for (int x = 0; x < N; x++)
                if (!inFinder(x, y) && rnd.nextInt(100) < 48) g2.fillRect(Math.round(x * m), Math.round(y * m), (int) Math.ceil(m), (int) Math.ceil(m));
        finder(g2, 0, 0, m);
        finder(g2, N - 7, 0, m);
        finder(g2, 0, N - 7, m);
        g2.dispose();
    }

    private static boolean inFinder(int x, int y) {
        return (x < 8 && y < 8) || (x >= N - 8 && y < 8) || (x < 8 && y >= N - 8);
    }

    private static void finder(Graphics2D g2, int fx, int fy, float m) {
        g2.setColor(new Color(0x1C1511));
        g2.fillRect(Math.round(fx * m), Math.round(fy * m), Math.round(7 * m), Math.round(7 * m));
        g2.setColor(Color.WHITE);
        g2.fillRect(Math.round((fx + 1) * m), Math.round((fy + 1) * m), Math.round(5 * m), Math.round(5 * m));
        g2.setColor(new Color(0x1C1511));
        g2.fillRect(Math.round((fx + 2) * m), Math.round((fy + 2) * m), Math.round(3 * m), Math.round(3 * m));
    }
}
