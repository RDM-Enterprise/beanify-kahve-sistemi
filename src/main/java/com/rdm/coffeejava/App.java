package com.rdm.coffeejava;

import com.rdm.coffeejava.ui.MainFrame;
import com.rdm.coffeejava.ui.Theme;

import javax.swing.SwingUtilities;

/** Coffee Java – Özelleştirilebilir Kahve Sipariş Sistemi giriş noktası. */
public class App {
    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Coffee Java");
        System.setProperty("apple.awt.application.appearance", "NSAppearanceNameDarkAqua");
        System.setProperty("flatlaf.uiScale.allowScaleDown", "true");
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new MainFrame().setVisible(true);
        });
    }
}
