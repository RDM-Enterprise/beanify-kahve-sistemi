package com.rdm.coffeejava.ui;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

import static com.rdm.coffeejava.ui.Theme.*;

/** Ortak bileşen fabrikası: tutarlı buton, etiket ve paneller. */
public final class UI {
    private UI() {}

    public static JLabel label(String text, float size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        return l;
    }

    public static JLabel title(String text) { return label(text, 20, Font.BOLD, TEXT); }
    public static JLabel section(String text) { return label(text, 14, Font.BOLD, TEXT); }
    public static JLabel muted(String text) { return label(text, 12, Font.PLAIN, MUTED); }

    private static String base(String bg, String fg, String hover, String border) {
        return "arc:14; background:" + bg + "; foreground:" + fg + "; hoverBackground:" + hover
                + "; borderColor:" + border + "; focusWidth:0; innerFocusWidth:0;";
    }

    public static JButton primary(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base(hex(ACCENT), hex(BG), hex(ACCENT_HOVER), hex(ACCENT))
                + " pressedBackground:#CC8A3A; borderWidth:0; font:bold; margin:9,18,9,18");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton secondary(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base(hex(SURFACE_2), hex(TEXT), hex(SURFACE_3), hex(BORDER))
                + " margin:5,12,5,12");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton danger(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base("#3A2420", hex(DANGER), "#4A2C26", "#5A3329")
                + " margin:5,12,5,12");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton link(String text, Color color) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        b.putClientProperty(FlatClientProperties.STYLE, "foreground:" + hex(color)
                + "; hoverBackground:" + hex(SURFACE_2) + "; focusWidth:0; margin:4,6,4,6");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Küçük kare −/+ butonları. */
    public static JButton small(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base(hex(SURFACE_2), hex(TEXT), hex(SURFACE_3), hex(BORDER))
                + " arc:10; margin:1,7,1,7; font:bold");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton round(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base(hex(ACCENT), hex(BG), hex(ACCENT_HOVER), hex(ACCENT))
                + " arc:999; borderWidth:0; margin:2,7,2,7; font:bold +2");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JToggleButton chip(String text) {
        JToggleButton b = new JToggleButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base(hex(SURFACE), hex(TEXT), hex(SURFACE_2), hex(BORDER))
                + " arc:999; selectedBackground:" + hex(ACCENT) + "; selectedForeground:" + hex(BG) + "; margin:6,14,6,14");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Seçim kartı (boyut, süt, ödeme yöntemi). */
    public static JToggleButton tile(String text) {
        JToggleButton b = new JToggleButton(text);
        Runnable syncStyle = () -> {
            String border = b.isSelected() ? hex(ACCENT) : hex(BORDER);
            String bw = b.isSelected() ? "1.5" : "1";
            b.putClientProperty(FlatClientProperties.STYLE, base(hex(SURFACE_2), hex(TEXT), hex(SURFACE_3), border)
                    + " arc:12; borderWidth:" + bw
                    + "; selectedBackground:" + hex(ACCENT_SOFT) + "; selectedForeground:" + hex(ACCENT)
                    + "; margin:6,10,6,10");
        };
        syncStyle.run();
        b.addItemListener(e -> syncStyle.run());
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JPanel transparent(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    public static JPanel vbox() {
        JPanel p = transparent(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    public static JPanel flow(int align, int hgap) {
        return transparent(new FlowLayout(align, hgap, 0));
    }

    public static Border pad(int t, int l, int b, int r) { return BorderFactory.createEmptyBorder(t, l, b, r); }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

    /** Sol ve sağ etiketli özet satırı. */
    public static JPanel summaryRow(JLabel left, JLabel right) {
        JPanel p = transparent(new BorderLayout());
        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    public static JComponent separator() {
        JPanel s = new JPanel();
        s.setBackground(BORDER);
        s.setPreferredSize(new Dimension(10, 1));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    /** BoxLayout içinde sola hizalı ve dikeyde esnemeyen bileşen ekler. */
    public static void addRow(JPanel box, JComponent c, int gapAfter) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        box.add(c);
        if (gapAfter > 0) box.add(Box.createVerticalStrut(gapAfter));
    }
}
