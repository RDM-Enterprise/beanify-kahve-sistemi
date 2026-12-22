package com.rdm.coffeejava.ui.components;

import com.rdm.coffeejava.model.*;
import com.rdm.coffeejava.model.MenuItem;
import com.rdm.coffeejava.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/** Özelleştirme atölyesindeki canlı, katmanlı bardak önizlemesi. */
public class LayeredCupView extends JComponent {
    private record Layer(String label, Color color, float units) {}

    private CoffeeConfig config;

    public LayeredCupView() { setPreferredSize(new Dimension(380, 360)); }

    public void setConfig(CoffeeConfig config) { this.config = config; repaint(); }

    private List<Layer> layers() {
        List<Layer> l = new ArrayList<>();
        MenuItem it = config.item();
        boolean cold = it.isCold();
        if (config.totalSyrupPumps() > 0) {
            String names = config.syrups().keySet().stream().map(Syrup::label).collect(Collectors.joining(", "));
            l.add(new Layer(names, new Color(0xB86E25), 0.5f + 0.3f * config.totalSyrupPumps()));
        }
        if (config.extras().contains(Extra.CHOCOLATE_SAUCE)) l.add(new Layer("Çikolata Sosu", new Color(0x4A2516), 0.6f));
        if (it.isMatcha()) l.add(new Layer("Matcha", new Color(0x7FA65A), 1.2f + 0.4f * config.shots()));
        else l.add(new Layer("Espresso Shot", new Color(0x3A2214), 0.9f * config.shots()));
        if (config.milk() != MilkType.NONE) {
            l.add(new Layer((cold ? "Soğuk " : "Sıcak ") + config.milk().label().replace("Tam Yağlı", "Süt"),
                    cold ? new Color(0xD9C2A5) : new Color(0xEBDCC8), 3.2f));
            if (!cold) l.add(new Layer("Süt Köpüğü", new Color(0xF8F1E7), 1.0f));
        } else if (!it.id().equals("espresso")) {
            l.add(new Layer(cold ? "Soğuk Su" : "Sıcak Su", new Color(0x6B4428), 2.6f));
        }
        if (config.extras().contains(Extra.CREAM)) l.add(new Layer("Krema", new Color(0xFFFBF4), 0.9f));
        return l;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (config == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        boolean cold = config.item().isCold();

        float sizeF = switch (config.size()) { case SMALL -> 0.78f; case MEDIUM -> 0.89f; case LARGE -> 1f; };
        float maxH = Math.min(h * 0.56f, 265f);
        float cupH = maxH * sizeF;
        float cupW = (cold ? maxH * 0.64f : maxH * 0.82f) * (0.88f + 0.12f * sizeF);
        float cx = w * 0.37f, bottom = h * 0.80f, top = bottom - cupH;

        // gölge + glow
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx, bottom - cupH / 2), cupH * 1.15f,
                new float[]{0f, 1f}, new Color[]{new Color(255, 190, 120, 55), new Color(255, 190, 120, 0)}));
        g2.fill(new Ellipse2D.Float(cx - cupH * 1.15f, bottom - cupH * 1.6f, cupH * 2.3f, cupH * 2.3f));
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fill(new Ellipse2D.Float(cx - cupW * 0.62f, bottom - 8, cupW * 1.24f, 18));

        float bw = cupW * (cold ? 0.76f : 0.82f), r = cupW * 0.18f;
        Path2D cup = new Path2D.Float();
        cup.moveTo(cx - cupW / 2, top);
        cup.lineTo(cx + cupW / 2, top);
        cup.lineTo(cx + bw / 2, bottom - r);
        cup.quadTo(cx + bw / 2, bottom, cx + bw / 2 - r, bottom);
        cup.lineTo(cx - bw / 2 + r, bottom);
        cup.quadTo(cx - bw / 2, bottom, cx - bw / 2, bottom - r);
        cup.closePath();

        if (!cold) {
            g2.setStroke(new BasicStroke(cupW * 0.065f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 255, 255, 105));
            g2.draw(new Arc2D.Float(cx + cupW * 0.30f, top + cupH * 0.18f, cupW * 0.38f, cupH * 0.52f, -100, 200, Arc2D.OPEN));
        }

        List<Layer> ls = layers();
        float total = 0;
        for (Layer l : ls) total += l.units();
        float fillH = cupH * 0.90f, unit = fillH / total;
        float[] mids = new float[ls.size()];

        Shape oldClip = g2.getClip();
        g2.clip(cup);
        float y = bottom;
        for (int i = 0; i < ls.size(); i++) {
            Layer l = ls.get(i);
            float lh = l.units() * unit;
            g2.setPaint(new GradientPaint(0, y - lh, brighten(l.color(), 1.12f), 0, y, l.color()));
            g2.fill(new Rectangle2D.Float(0, y - lh - 1, w, lh + 1));
            mids[i] = y - lh / 2;
            y -= lh;
        }
        if (cold) {
            int cubes = config.extras().contains(Extra.EXTRA_ICE) ? 6 : 3;
            Random rnd = new Random(7);
            for (int i = 0; i < cubes; i++) {
                float c = cupW * 0.24f;
                float x = cx - cupW * 0.38f + rnd.nextFloat() * cupW * 0.55f;
                float yy = y + rnd.nextFloat() * fillH * 0.45f;
                RoundRectangle2D cube = new RoundRectangle2D.Float(x, yy, c, c, c * 0.3f, c * 0.3f);
                g2.setColor(new Color(255, 255, 255, 55));
                g2.fill(cube);
                g2.setColor(new Color(255, 255, 255, 120));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(cube);
            }
        }
        if (config.extras().contains(Extra.CINNAMON)) {
            Random rnd = new Random(3);
            g2.setColor(new Color(0x8B4A1E));
            for (int i = 0; i < 40; i++) {
                float x = cx - cupW / 2 + rnd.nextFloat() * cupW;
                g2.fill(new Ellipse2D.Float(x, y + rnd.nextFloat() * 8, 2.5f, 2.5f));
            }
        }
        g2.setClip(oldClip);

        g2.setColor(new Color(255, 255, 255, 22));
        g2.fill(cup);
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(new Color(255, 255, 255, 165));
        g2.draw(cup);
        // 3D cam ağız halkası (rim)
        float rimH = cupW * 0.13f;
        Ellipse2D rim = new Ellipse2D.Float(cx - cupW / 2, top - rimH / 2, cupW, rimH);
        g2.setColor(new Color(255, 255, 255, 35));
        g2.fill(rim);
        g2.setColor(new Color(255, 255, 255, 175));
        g2.draw(rim);
        g2.setStroke(new BasicStroke(cupW * 0.035f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(255, 255, 255, 80));
        g2.draw(new Line2D.Float(cx - cupW / 2 + cupW * 0.1f, top + cupH * 0.1f, cx - bw / 2 + cupW * 0.1f, bottom - cupH * 0.15f));
        if (cold) {
            g2.setStroke(new BasicStroke(cupW * 0.06f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(0xE5A04B));
            g2.draw(new Line2D.Float(cx + cupW * 0.08f, bottom - cupH * 0.3f, cx + cupW * 0.3f, top - cupH * 0.12f));
        }

        // etiketler
        g2.setFont(Theme.font(Font.BOLD, 12.5f));
        float labelX = cx + cupW / 2 + 26;
        float lastY = Float.MAX_VALUE;
        for (int i = 0; i < ls.size(); i++) {
            float ly = Math.min(mids[i], lastY - 22);
            lastY = ly;
            g2.setColor(new Color(255, 255, 255, 110));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new Line2D.Float(cx + cupW * 0.25f, mids[i], labelX - 18, ly));
            g2.draw(new Line2D.Float(labelX - 18, ly, labelX - 6, ly));
            g2.fill(new Ellipse2D.Float(cx + cupW * 0.25f - 2.5f, mids[i] - 2.5f, 5, 5));
            g2.setColor(Theme.TEXT);
            g2.drawString(ls.get(i).label(), labelX, ly + 4.5f);
        }
        g2.dispose();
    }

    private static Color brighten(Color c, float f) {
        return new Color(Math.min(255, (int) (c.getRed() * f)), Math.min(255, (int) (c.getGreen() * f)),
                Math.min(255, (int) (c.getBlue() * f)));
    }
}
