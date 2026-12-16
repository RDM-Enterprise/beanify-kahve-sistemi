package com.rdm.beanify;

import com.rdm.beanify.ui.MainFrame;
import com.rdm.beanify.ui.Theme;

import javax.swing.SwingUtilities;

/** Beanify – Özelleştirilebilir Kahve Sipariş Sistemi giriş noktası. */
public class App {
    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Beanify");
        System.setProperty("apple.awt.application.appearance", "NSAppearanceNameDarkAqua");
        System.setProperty("flatlaf.uiScale.allowScaleDown", "true");
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new MainFrame().setVisible(true);
        });
    }
}
