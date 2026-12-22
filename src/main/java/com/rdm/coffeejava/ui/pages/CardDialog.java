package com.rdm.coffeejava.ui.pages;

import com.rdm.coffeejava.payment.CardPayment;
import com.rdm.coffeejava.service.AuthService;
import com.rdm.coffeejava.ui.UI;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

/** Basit kart bilgisi formu (demo). */
final class CardDialog {
    private CardDialog() {}

    static Optional<String> ask(Component parent) {
        var u = AuthService.get().currentUser();
        JTextField name = new JTextField(u != null ? u.name() : "Ad Soyad", 20);
        JTextField number = new JTextField("4242 4242 4242 4242", 20);
        JTextField exp = new JTextField("12/28", 6);
        JPasswordField cvc = new JPasswordField("123", 4);

        JPanel p = new JPanel(new GridLayout(0, 1, 0, 4));
        p.add(UI.muted("Kart Üzerindeki İsim"));
        p.add(name);
        p.add(UI.muted("Kart Numarası"));
        p.add(number);
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        JPanel e = new JPanel(new BorderLayout());
        e.add(UI.muted("Son Kullanma"), BorderLayout.NORTH);
        e.add(exp);
        JPanel c = new JPanel(new BorderLayout());
        c.add(UI.muted("CVC"), BorderLayout.NORTH);
        c.add(cvc);
        row.add(e);
        row.add(c);
        p.add(row);

        while (true) {
            int r = JOptionPane.showConfirmDialog(parent, p, "Kart ile Ödeme", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return Optional.empty();
            String err = null;
            if (name.getText().isBlank()) err = "İsim boş olamaz.";
            else if (!CardPayment.isValid(number.getText())) err = "Kart numarası geçersiz (Luhn kontrolü).";
            else if (!exp.getText().matches("(0[1-9]|1[0-2])/\\d{2}")) err = "Son kullanma tarihi AA/YY formatında olmalı.";
            else if (!new String(cvc.getPassword()).matches("\\d{3,4}")) err = "CVC 3 veya 4 haneli olmalı.";
            if (err == null) return Optional.of(number.getText());
            JOptionPane.showMessageDialog(parent, err, "Hatalı Bilgi", JOptionPane.WARNING_MESSAGE);
        }
    }
}
