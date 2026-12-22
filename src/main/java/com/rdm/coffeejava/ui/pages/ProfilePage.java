package com.rdm.coffeejava.ui.pages;

import com.rdm.coffeejava.model.Order;
import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.service.AppSettings;
import com.rdm.coffeejava.service.AuthResult;
import com.rdm.coffeejava.service.AuthService;
import com.rdm.coffeejava.service.OrderService;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.MainFrame;
import com.rdm.coffeejava.ui.Theme;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.UI.Avatar;
import com.rdm.coffeejava.ui.UI.RoundedPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

import static com.rdm.coffeejava.ui.Theme.*;

/** Profil, JSON tabanlı hesap bilgileri düzenleme, hesap silme ve sipariş geçmişi. */
public class ProfilePage extends JPanel implements MainFrame.Refreshable {
    private final MainFrame nav;
    private final Avatar avatar = new Avatar(AuthService.get().currentUser(), 72);
    private final JLabel nameLabel = UI.label("", 18, Font.BOLD, TEXT);
    private final JLabel contactLabel = UI.muted("");
    private final JLabel tierLabel = UI.label("", 12.5f, Font.BOLD, ACCENT);
    private final JLabel metaLabel = UI.muted("");
    private final JLabel points = UI.label("", 26, Font.BOLD, ACCENT);
    private final JLabel reward = UI.muted("");
    private final JProgressBar progress = new JProgressBar(0, User.REWARD_THRESHOLD);
    private final JLabel countLabel = UI.muted("");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"No", "Ürünler", "Şube", "Tutar", "Ödeme", "Durum", "Tarih"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public ProfilePage(MainFrame nav) {
        super(new BorderLayout(0, 16));
        this.nav = nav;
        setBackground(BG);
        setBorder(UI.pad(20, 24, 20, 24));

        JPanel head = UI.transparent(new BorderLayout());
        head.add(UI.title("Profilim"), BorderLayout.WEST);
        JPanel actions = UI.flow(FlowLayout.RIGHT, 8);
        JButton editBtn = UI.secondary("Bilgilerimi Düzenle");
        editBtn.setIcon(Icons.of(Icons.Type.EDIT, 14, TEXT));
        editBtn.addActionListener(e -> openEditDialog());
        JButton logoutBtn = UI.secondary("Oturumu Kapat");
        logoutBtn.setIcon(Icons.of(Icons.Type.LOGOUT, 14, TEXT));
        logoutBtn.addActionListener(e -> nav.logout());
        JButton deleteBtn = UI.danger("Hesabı Sil");
        deleteBtn.setIcon(Icons.of(Icons.Type.TRASH, 14, DANGER));
        deleteBtn.addActionListener(e -> nav.deleteAccount());
        actions.add(editBtn);
        actions.add(logoutBtn);
        actions.add(deleteBtn);
        head.add(actions, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel(new BorderLayout(18, 0), SURFACE, 18);
        card.setBorderColor(BORDER);
        card.setBorder(UI.pad(18, 20, 18, 20));
        card.add(avatar, BorderLayout.WEST);

        JPanel info = UI.vbox();
        info.add(nameLabel);
        info.add(Box.createVerticalStrut(2));
        info.add(contactLabel);
        info.add(Box.createVerticalStrut(6));
        info.add(tierLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(metaLabel);
        for (Component comp : info.getComponents()) ((JComponent) comp).setAlignmentX(LEFT_ALIGNMENT);
        card.add(info, BorderLayout.CENTER);

        JPanel pts = UI.vbox();
        pts.setPreferredSize(new Dimension(320, 96));
        pts.add(UI.muted("Sadakat Puanı"));
        pts.add(points);
        progress.setAlignmentX(LEFT_ALIGNMENT);
        progress.putClientProperty("FlatLaf.style", "foreground:" + hex(ACCENT) + "; background:" + hex(SURFACE_3) + "; arc:999");
        pts.add(progress);
        pts.add(Box.createVerticalStrut(4));
        pts.add(reward);
        for (Component comp : pts.getComponents()) ((JComponent) comp).setAlignmentX(LEFT_ALIGNMENT);
        card.add(pts, BorderLayout.EAST);

        RoundedPanel hist = new RoundedPanel(new BorderLayout(0, 10), SURFACE, 18);
        hist.setBorderColor(BORDER);
        hist.setBorder(UI.pad(16, 18, 16, 18));
        JPanel histHead = UI.transparent(new BorderLayout());
        histHead.add(UI.label("Kişisel Sipariş Geçmişi", 15, Font.BOLD, TEXT), BorderLayout.WEST);
        histHead.add(countLabel, BorderLayout.EAST);
        hist.add(histHead, BorderLayout.NORTH);
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setBackground(SURFACE);
        table.getColumnModel().getColumn(0).setMaxWidth(72);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(165);
        table.getColumnModel().getColumn(6).setPreferredWidth(125);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(SURFACE);
        hist.add(sp, BorderLayout.CENTER);

        JPanel center = UI.transparent(new BorderLayout(0, 16));
        center.add(card, BorderLayout.NORTH);
        center.add(hist, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        AuthService.get().addListener(this::onShow);
        OrderService.get().addListener(o -> onShow());
        onShow();
    }

    private void openEditDialog() {
        User u = AuthService.get().currentUser();
        if (u == null) return;

        JTextField nameField = new JTextField(u.name(), 22);
        JTextField phoneField = new JTextField(u.phone(), 22);
        JComboBox<String> branchBox = new JComboBox<>(AppSettings.BRANCHES.toArray(String[]::new));
        if (u.favoriteBranch() != null) branchBox.setSelectedItem(u.favoriteBranch());
        JPasswordField newPass = new JPasswordField(22);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 5));
        form.add(UI.muted("Ad Soyad"));
        form.add(nameField);
        form.add(UI.muted("Telefon Numarası"));
        form.add(phoneField);
        form.add(UI.muted("Favori Şube"));
        form.add(branchBox);
        form.add(UI.muted("Yeni Şifre (değiştirmek istemiyorsanız boş bırakın)"));
        form.add(newPass);

        int r = JOptionPane.showConfirmDialog(this, form, "Profil Bilgilerini Düzenle",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;

        AuthResult res = AuthService.get().updateProfile(
                nameField.getText(),
                phoneField.getText(),
                (String) branchBox.getSelectedItem(),
                new String(newPass.getPassword()));
        if (!res.success()) {
            JOptionPane.showMessageDialog(this, res.message(), "Güncelleme Hatası", JOptionPane.WARNING_MESSAGE);
        } else {
            nav.toast("Profil güncellendi", res.message());
        }
    }

    @Override
    public void onShow() {
        User u = AuthService.get().currentUser();
        avatar.setUser(u);
        if (u == null) {
            nameLabel.setText("Oturum Açılmadı");
            contactLabel.setText("-");
            tierLabel.setText("");
            metaLabel.setText("");
            points.setText("0 ★");
            progress.setValue(0);
            reward.setText("");
            countLabel.setText("");
            model.setRowCount(0);
            return;
        }

        nameLabel.setText(u.name() + "  (" + u.id() + ")");
        String phonePart = u.phone().isBlank() ? "" : "  •  " + u.phone();
        contactLabel.setText(u.email() + phonePart);
        tierLabel.setText(u.membershipTier());
        metaLabel.setText("Favori Şube: " + (u.favoriteBranch() != null ? u.favoriteBranch() : "-"));

        points.setText(u.points() + " ★");
        if (u.canRedeemFreeCoffee()) {
            progress.setValue(User.REWARD_THRESHOLD);
            reward.setForeground(SUCCESS);
            reward.setText(u.availableFreeCoffees() + " adet ücretsiz kahve hakkınız hazır! (Sepette kullanın)");
        } else {
            int toNext = User.REWARD_THRESHOLD - u.points();
            progress.setValue(u.points());
            reward.setForeground(MUTED);
            reward.setText("Ücretsiz kahveye " + toNext + " puan kaldı");
        }

        model.setRowCount(0);
        var myOrders = OrderService.get().customerOrders();
        countLabel.setText("Toplam " + myOrders.size() + " sipariş  •  data/orders.json");
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        for (Order o : myOrders) {
            String branch = (o.branch() == null || o.branch().isBlank()) ? "-" : o.branch();
            model.addRow(new Object[]{"#" + o.number(), o.detailedItems(), branch, Theme.money(o.total()),
                    o.paymentName(), o.status().label(), o.createdAt().format(f)});
        }
    }
}
