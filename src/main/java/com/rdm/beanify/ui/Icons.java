package com.rdm.beanify.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Harici dosya gerektirmeyen, Java2D ile çizilen basit ikonlar. */
public final class Icons {
    public enum Type { CUP, CLOCK, USER, BARISTA, GEAR, LOGOUT, BELL, SEARCH, TRASH, EDIT, PIN, CART, CARD, CASH, QR, BACK, CLOSE, CHECK, ARROW, STAR }

    private Icons() {}

    public static Icon of(Type type, int size, Color color) { return new Glyph(type, size, color); }

    private record Glyph(Type type, int size, Color color) implements Icon {
        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.scale(size / 16.0, size / 16.0);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (type) {
                case CUP -> {
                    g2.draw(new RoundRectangle2D.Float(2.5f, 6, 8.5f, 7.5f, 3, 3));
                    g2.draw(new Arc2D.Float(9.5f, 7, 4.5f, 4.5f, -90, 180, Arc2D.OPEN));
                    g2.draw(new Line2D.Float(5, 1.5f, 5, 4));
                    g2.draw(new Line2D.Float(8, 1.5f, 8, 4));
                }
                case CLOCK -> {
                    g2.draw(new Ellipse2D.Float(2, 2, 12, 12));
                    g2.draw(new Line2D.Float(8, 8, 8, 4.5f));
                    g2.draw(new Line2D.Float(8, 8, 10.5f, 9.5f));
                }
                case USER -> {
                    g2.draw(new Ellipse2D.Float(5, 1.5f, 6, 6));
                    g2.draw(new Arc2D.Float(2, 9, 12, 11, 0, 180, Arc2D.OPEN));
                }
                case BARISTA -> {
                    g2.draw(new RoundRectangle2D.Float(2, 1.5f, 12, 4, 2, 2));
                    g2.draw(new Line2D.Float(6, 5.5f, 6, 7.5f));
                    g2.draw(new Line2D.Float(10, 5.5f, 10, 7.5f));
                    g2.draw(new RoundRectangle2D.Float(4.5f, 9, 7, 5.5f, 2, 2));
                }
                case GEAR -> {
                    g2.draw(new Ellipse2D.Float(5, 5, 6, 6));
                    for (int i = 0; i < 8; i++) {
                        double a = Math.PI / 4 * i;
                        g2.draw(new Line2D.Double(8 + Math.cos(a) * 4.5, 8 + Math.sin(a) * 4.5,
                                8 + Math.cos(a) * 6.5, 8 + Math.sin(a) * 6.5));
                    }
                }
                case LOGOUT -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(9, 3); p.lineTo(3, 3); p.lineTo(3, 13); p.lineTo(9, 13);
                    g2.draw(p);
                    g2.draw(new Line2D.Float(6.5f, 8, 14, 8));
                    g2.draw(new Line2D.Float(11, 5, 14, 8));
                    g2.draw(new Line2D.Float(11, 11, 14, 8));
                }
                case BELL -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(3, 12); p.lineTo(4.5f, 10); p.lineTo(4.5f, 7);
                    p.curveTo(4.5f, 2.5f, 11.5f, 2.5f, 11.5f, 7);
                    p.lineTo(11.5f, 10); p.lineTo(13, 12); p.closePath();
                    g2.draw(p);
                    g2.draw(new Line2D.Float(7, 14, 9, 14));
                }
                case SEARCH -> {
                    g2.draw(new Ellipse2D.Float(2, 2, 9, 9));
                    g2.draw(new Line2D.Float(10, 10, 14, 14));
                }
                case TRASH -> {
                    g2.draw(new Line2D.Float(2.5f, 4, 13.5f, 4));
                    g2.draw(new Line2D.Float(6, 2, 10, 2));
                    Path2D p = new Path2D.Float();
                    p.moveTo(4, 4); p.lineTo(5, 14); p.lineTo(11, 14); p.lineTo(12, 4);
                    g2.draw(p);
                }
                case EDIT -> {
                    g2.draw(new Line2D.Float(3, 13, 12, 4));
                    g2.draw(new Line2D.Float(10.5f, 2.5f, 13.5f, 5.5f));
                    g2.draw(new Line2D.Float(3, 13, 2.5f, 13.5f));
                }
                case PIN -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(8, 14.5f); p.curveTo(3, 9, 3, 6.5f, 3, 6);
                    p.curveTo(3, 0.5f, 13, 0.5f, 13, 6); p.curveTo(13, 6.5f, 13, 9, 8, 14.5f);
                    g2.draw(p);
                    g2.draw(new Ellipse2D.Float(6.5f, 4.5f, 3, 3));
                }
                case CART -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(1.5f, 2.5f); p.lineTo(3.5f, 2.5f); p.lineTo(5, 10.5f); p.lineTo(12.5f, 10.5f); p.lineTo(14, 5); p.lineTo(4.2f, 5);
                    g2.draw(p);
                    g2.fill(new Ellipse2D.Float(5, 12, 2.4f, 2.4f));
                    g2.fill(new Ellipse2D.Float(10.5f, 12, 2.4f, 2.4f));
                }
                case CARD -> {
                    g2.draw(new RoundRectangle2D.Float(1.5f, 3.5f, 13, 9, 2, 2));
                    g2.draw(new Line2D.Float(1.5f, 6.5f, 14.5f, 6.5f));
                    g2.draw(new Line2D.Float(4, 10, 7, 10));
                }
                case CASH -> {
                    g2.draw(new RoundRectangle2D.Float(1.5f, 4, 13, 8, 1.5f, 1.5f));
                    g2.draw(new Ellipse2D.Float(6, 6, 4, 4));
                }
                case QR -> {
                    g2.draw(new Rectangle2D.Float(2, 2, 4.5f, 4.5f));
                    g2.draw(new Rectangle2D.Float(9.5f, 2, 4.5f, 4.5f));
                    g2.draw(new Rectangle2D.Float(2, 9.5f, 4.5f, 4.5f));
                    g2.fill(new Rectangle2D.Float(9.5f, 9.5f, 2, 2));
                    g2.fill(new Rectangle2D.Float(12, 12, 2, 2));
                }
                case BACK -> {
                    g2.draw(new Line2D.Float(3, 8, 13, 8));
                    g2.draw(new Line2D.Float(3, 8, 7, 4));
                    g2.draw(new Line2D.Float(3, 8, 7, 12));
                }
                case ARROW -> {
                    g2.draw(new Line2D.Float(3, 8, 13, 8));
                    g2.draw(new Line2D.Float(13, 8, 9, 4));
                    g2.draw(new Line2D.Float(13, 8, 9, 12));
                }
                case CLOSE -> {
                    g2.draw(new Line2D.Float(4, 4, 12, 12));
                    g2.draw(new Line2D.Float(12, 4, 4, 12));
                }
                case CHECK -> {
                    g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    Path2D p = new Path2D.Float();
                    p.moveTo(3, 8.5f); p.lineTo(6.5f, 12); p.lineTo(13, 4.5f);
                    g2.draw(p);
                }
                case STAR -> {
                    Path2D p = new Path2D.Float();
                    for (int i = 0; i < 10; i++) {
                        double r = i % 2 == 0 ? 7 : 3;
                        double a = -Math.PI / 2 + Math.PI / 5 * i;
                        double px = 8 + Math.cos(a) * r, py = 8.5 + Math.sin(a) * r;
                        if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
                    }
                    p.closePath();
                    g2.fill(p);
                }
            }
            g2.dispose();
        }
    }
}
