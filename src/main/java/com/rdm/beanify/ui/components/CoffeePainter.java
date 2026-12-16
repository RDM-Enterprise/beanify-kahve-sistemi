package com.rdm.beanify.ui.components;

import com.rdm.beanify.model.MenuItem;

import java.awt.*;
import java.awt.geom.*;

/** Ürün görsellerini (fincan / bardak) vektörel olarak çizer. */
public final class CoffeePainter {
    private CoffeePainter() {}

    public static void paint(Graphics2D g2, MenuItem item, float w, float h) {
        switch (item.cupStyle()) {
            case GLASS -> glass(g2, item, w, h);
            case ESPRESSO_CUP -> mug(g2, item, w, h, 0.50f);
            default -> mug(g2, item, w, h, 0.68f);
        }
    }

    private static void mug(Graphics2D g2, MenuItem item, float w, float h, float scale) {
        float s = Math.min(w * 0.8f, h) * scale;
        float cx = w / 2f - s * 0.06f, baseY = h * 0.86f;

        g2.setColor(new Color(0, 0, 0, 90));
        g2.fill(new Ellipse2D.Float(cx - s * 0.78f, baseY - s * 0.07f, s * 1.56f, s * 0.22f));

        Ellipse2D saucer = new Ellipse2D.Float(cx - s * 0.72f, baseY - s * 0.17f, s * 1.44f, s * 0.28f);
        g2.setPaint(new GradientPaint(0, (float) saucer.getY(), new Color(0xF4EEE6), 0, (float) saucer.getMaxY(), new Color(0xA89C90)));
        g2.fill(saucer);

        float cw = s * 0.82f, ch = s * 0.66f, top = baseY - s * 0.08f - ch;

        g2.setStroke(new BasicStroke(s * 0.075f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0xD5CBBF));
        g2.draw(new Ellipse2D.Float(cx + cw * 0.34f, top + ch * 0.16f, s * 0.30f, s * 0.34f));

        Path2D body = new Path2D.Float();
        body.moveTo(cx - cw / 2, top);
        body.lineTo(cx + cw / 2, top);
        body.curveTo(cx + cw / 2, top + ch * 0.85f, cx + cw * 0.32f, top + ch, cx, top + ch);
        body.curveTo(cx - cw * 0.32f, top + ch, cx - cw / 2, top + ch * 0.85f, cx - cw / 2, top);
        body.closePath();
        g2.setPaint(new GradientPaint(cx - cw / 2, 0, Color.WHITE, cx + cw / 2, 0, new Color(0xB9AEA2)));
        g2.fill(body);

        float rimH = s * 0.18f;
        Ellipse2D rim = new Ellipse2D.Float(cx - cw / 2, top - rimH / 2, cw, rimH);
        g2.setColor(new Color(0xEFE8DF));
        g2.fill(rim);
        float inset = s * 0.04f;
        Ellipse2D liquid = new Ellipse2D.Float(cx - cw / 2 + inset, top - rimH / 2 + inset * 0.6f, cw - inset * 2, rimH - inset * 1.2f);
        g2.setColor(item.liquid());
        g2.fill(liquid);

        float fw = (float) liquid.getWidth() * 0.82f, fh = (float) liquid.getHeight() * 0.78f;
        Ellipse2D foam = new Ellipse2D.Float(cx - fw / 2, top - fh / 2, fw, fh);
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx, top), fw / 2, new float[]{0f, 0.7f, 1f},
                new Color[]{item.top(), item.top(), item.liquid()}));
        g2.fill(foam);

        if (item.latteArt()) heart(g2, cx, top, s * 0.11f, new Color(0xFFF7EC));
    }

    private static void heart(Graphics2D g2, float cx, float cy, float r, Color c) {
        Path2D p = new Path2D.Float();
        p.moveTo(0, 0.45);
        p.curveTo(-1.1, -0.2, -0.5, -1.0, 0, -0.35);
        p.curveTo(0.5, -1.0, 1.1, -0.2, 0, 0.45);
        AffineTransform at = new AffineTransform();
        at.translate(cx, cy);
        at.scale(r, r * 0.55);
        g2.setColor(c);
        g2.fill(at.createTransformedShape(p));
    }

    private static void glass(Graphics2D g2, MenuItem item, float w, float h) {
        float s = Math.min(w * 0.8f, h);
        float gh = s * 0.72f, topW = s * 0.44f, botW = s * 0.34f;
        float cx = w / 2f, baseY = h * 0.90f, top = baseY - gh;

        g2.setColor(new Color(0, 0, 0, 90));
        g2.fill(new Ellipse2D.Float(cx - botW * 0.8f, baseY - s * 0.04f, botW * 1.6f, s * 0.08f));

        Path2D glass = new Path2D.Float();
        glass.moveTo(cx - topW / 2, top);
        glass.lineTo(cx + topW / 2, top);
        glass.lineTo(cx + botW / 2, baseY);
        glass.lineTo(cx - botW / 2, baseY);
        glass.closePath();

        float liqTop = top + gh * 0.12f;
        Area liq = new Area(glass);
        liq.intersect(new Area(new Rectangle2D.Float(0, liqTop, w, h)));
        g2.setPaint(new GradientPaint(0, baseY, item.liquid(), 0, liqTop, item.top()));
        g2.fill(liq);

        float[][] cubes = {{-0.30f, -0.03f, 0.13f}, {0.04f, 0.03f, 0.12f}, {-0.12f, 0.14f, 0.11f}};
        for (float[] cb : cubes) {
            float c = s * cb[2];
            RoundRectangle2D cube = new RoundRectangle2D.Float(cx + topW * cb[0], liqTop + s * cb[1], c, c, c * 0.3f, c * 0.3f);
            g2.setColor(new Color(255, 255, 255, 60));
            g2.fill(cube);
            g2.setColor(new Color(255, 255, 255, 110));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(cube);
        }

        g2.setStroke(new BasicStroke(s * 0.035f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0xEADCCB));
        g2.draw(new Line2D.Float(cx + topW * 0.10f, baseY - gh * 0.3f, cx + topW * 0.34f, top - s * 0.12f));

        g2.setColor(new Color(255, 255, 255, 35));
        g2.fill(glass);
        g2.setStroke(new BasicStroke(1.4f));
        g2.setColor(new Color(255, 255, 255, 130));
        g2.draw(glass);
        g2.setStroke(new BasicStroke(s * 0.02f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(255, 255, 255, 70));
        g2.draw(new Line2D.Float(cx - topW / 2 + s * 0.04f, top + gh * 0.1f, cx - botW / 2 + s * 0.04f, baseY - gh * 0.12f));
    }
}
