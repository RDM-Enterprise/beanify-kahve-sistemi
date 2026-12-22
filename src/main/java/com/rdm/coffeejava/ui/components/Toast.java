package com.rdm.coffeejava.ui.components;

import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.Theme;
import com.rdm.coffeejava.ui.UI;

import javax.swing.*;
import java.awt.*;

/** Pencerenin altında kısa süre görünen bildirim. */
public final class Toast {
    private static JComponent current;

    private Toast() {}

    public static void show(JFrame frame, String title, String message) {
        JLayeredPane lp = frame.getLayeredPane();
        if (current != null) { lp.remove(current); }

        RoundedPanel p = new RoundedPanel(new BorderLayout(12, 0), new Color(0x3A2C21), 16);
        p.setBorderColor(Theme.ACCENT);
        p.setBorder(UI.pad(12, 16, 12, 18));
        JLabel icon = new JLabel(Icons.of(Icons.Type.CUP, 22, Theme.ACCENT));
        p.add(icon, BorderLayout.WEST);
        JPanel text = UI.vbox();
        text.add(UI.label(title, 13.5f, Font.BOLD, Theme.TEXT));
        if (message != null && !message.isBlank()) text.add(UI.label(message, 12, Font.PLAIN, Theme.MUTED));
        p.add(text, BorderLayout.CENTER);

        Dimension d = p.getPreferredSize();
        int x = (lp.getWidth() - d.width) / 2 + 100;
        int y = lp.getHeight() - d.height - 36;
        p.setBounds(x, y, d.width, d.height);
        lp.add(p, JLayeredPane.POPUP_LAYER);
        lp.revalidate();
        lp.repaint();
        current = p;

        Timer t = new Timer(3200, e -> {
            lp.remove(p);
            if (current == p) current = null;
            lp.repaint();
        });
        t.setRepeats(false);
        t.start();
    }
}
