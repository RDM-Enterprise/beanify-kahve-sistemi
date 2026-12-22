package com.rdm.coffeejava.ui.pages;

import com.rdm.coffeejava.service.AppSettings;
import com.rdm.coffeejava.service.Cart;
import com.rdm.coffeejava.service.DiscountService;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.MainFrame;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.UI.RoundedPanel;

import javax.swing.*;
import java.awt.*;

import static com.rdm.coffeejava.ui.Theme.*;

/** Ayarlar. */
public class SettingsPage extends JPanel {
    public SettingsPage(MainFrame nav) {
        super(new BorderLayout(0, 16));
        setBackground(BG);
        setBorder(UI.pad(20, 24, 20, 24));
        add(UI.title("Ayarlar"), BorderLayout.NORTH);

        AppSettings s = AppSettings.get();
        RoundedPanel card = new RoundedPanel(new BorderLayout(), SURFACE, 18);
        card.setBorderColor(BORDER);
        card.setBorder(UI.pad(20, 22, 20, 22));
        JPanel box = UI.vbox();

        UI.addRow(box, UI.section("Şube"), 6);
        JComboBox<String> branch = new JComboBox<>(AppSettings.BRANCHES.toArray(String[]::new));
        branch.setSelectedItem(s.branch());
        branch.addActionListener(e -> s.setBranch((String) branch.getSelectedItem()));
        s.addListener(() -> { if (!s.branch().equals(branch.getSelectedItem())) branch.setSelectedItem(s.branch()); });
        JPanel bw = UI.flow(FlowLayout.LEFT, 0);
        bw.add(branch);
        UI.addRow(box, bw, 20);

        UI.addRow(box, UI.section("Bildirimler"), 6);
        JCheckBox notif = new JCheckBox("Sipariş durumu değiştiğinde bildirim göster", s.notifications());
        notif.setOpaque(false);
        notif.addActionListener(e -> s.setNotifications(notif.isSelected()));
        UI.addRow(box, notif, 20);

        UI.addRow(box, UI.section("Sepet & Hesap"), 6);
        JPanel actions = UI.flow(FlowLayout.LEFT, 10);
        JButton clear = UI.secondary("Sepeti Temizle");
        clear.addActionListener(e -> { Cart.get().clear(); nav.toast("Sepet temizlendi", null); });
        JButton deleteAcc = UI.danger("Hesabı Sil");
        deleteAcc.setIcon(Icons.of(Icons.Type.TRASH, 14, DANGER));
        deleteAcc.addActionListener(e -> nav.deleteAccount());
        actions.add(clear);
        actions.add(deleteAcc);
        UI.addRow(box, actions, 20);

        UI.addRow(box, UI.section("Hakkında"), 6);
        UI.addRow(box, UI.label("<html>Coffee Java v1.0 — Java 21, Swing &amp; FlatLaf<br>"
                + "İndirim kodları: " + String.join(", ", DiscountService.codes()) + "</html>",
                12.5f, Font.PLAIN, MUTED), 0);

        card.add(box, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
    }
}
