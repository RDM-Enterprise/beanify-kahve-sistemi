package com.rdm.coffeejava.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;
import java.util.Map;

/** Renk paleti, FlatLaf kurulumu ve para formatı. */
public final class Theme {
    public static final Color BG = new Color(0x1C1511);
    public static final Color SIDEBAR = new Color(0x221913);
    public static final Color SURFACE = new Color(0x2B2119);
    public static final Color SURFACE_2 = new Color(0x382B21);
    public static final Color SURFACE_3 = new Color(0x45362A);
    public static final Color BORDER = new Color(0x4A3A2C);
    public static final Color ACCENT = new Color(0xE5A04B);
    public static final Color ACCENT_HOVER = new Color(0xF0B465);
    public static final Color ACCENT_SOFT = new Color(0x4A3420);
    public static final Color TEXT = new Color(0xF3E7D9);
    public static final Color MUTED = new Color(0xB09C88);
    public static final Color SUCCESS = new Color(0x7BC67E);
    public static final Color DANGER = new Color(0xE0705A);

    private static final Locale TR = Locale.of("tr", "TR");

    private Theme() {}

    public static void install() {
        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@accentColor", hex(ACCENT),
                "@background", hex(BG),
                "@foreground", hex(TEXT)));
        FlatDarkLaf.setup();
        UIManager.put("Component.arc", 14);
        UIManager.put("Button.arc", 14);
        UIManager.put("TextComponent.arc", 14);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.borderColor", BORDER);
        UIManager.put("Component.focusedBorderColor", ACCENT);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 8);
        UIManager.put("ScrollBar.track", BG);
        UIManager.put("ScrollBar.thumb", SURFACE_3);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("Slider.thumbColor", ACCENT);
        UIManager.put("Slider.trackValueColor", ACCENT);
        UIManager.put("Slider.trackColor", SURFACE_3);
        UIManager.put("CheckBox.icon.selectedBackground", ACCENT);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.selectionBackground", ACCENT_SOFT);
        UIManager.put("TableHeader.background", SURFACE_2);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("Panel.background", BG);
    }

    public static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    /** ₺92,00 */
    public static String money(double v) {
        return String.format(TR, "₺%,.2f", v);
    }

    /** ₺90 (kuruş yoksa) */
    public static String moneyShort(double v) {
        return v == Math.rint(v) ? String.format(TR, "₺%,.0f", v) : money(v);
    }

    public static Font font(int style, float size) {
        Font base = UIManager.getFont("Label.font");
        if (base == null) base = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        return base.deriveFont(style, size);
    }
}
