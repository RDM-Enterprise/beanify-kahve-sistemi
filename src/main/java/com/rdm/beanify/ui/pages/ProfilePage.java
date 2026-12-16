package com.rdm.beanify.ui.pages;

import com.rdm.beanify.model.Customer;
import com.rdm.beanify.model.Order;
import com.rdm.beanify.service.OrderService;
import com.rdm.beanify.ui.*;
import com.rdm.beanify.ui.components.Avatar;
import com.rdm.beanify.ui.components.RoundedPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

import static com.rdm.beanify.ui.Theme.*;

/** Profil & sipariş geçmişi. */
public class ProfilePage extends JPanel implements Refreshable {
    private final JLabel points = UI.label("", 26, Font.BOLD, ACCENT);
    private final JLabel reward = UI.muted("");
    private final JProgressBar progress = new JProgressBar(0, Customer.REWARD_THRESHOLD);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"No", "Ürünler", "Tutar", "Ödeme", "Durum", "Saat"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public ProfilePage(Navigator nav) {
        super(new BorderLayout(0, 16));
        setBackground(BG);
        setBorder(UI.pad(20, 24, 20, 24));
        add(UI.title("Profilim"), BorderLayout.NORTH);

        Customer c = Customer.current();
        RoundedPanel card = new RoundedPanel(new BorderLayout(18, 0), SURFACE, 18);
        card.setBorderColor(BORDER);
        card.setBorder(UI.pad(18, 20, 18, 20));
        card.add(new Avatar(c.initials(), 72), BorderLayout.WEST);
        JPanel info = UI.vbox();
        info.add(UI.label(c.name(), 18, Font.BOLD, TEXT));
        info.add(UI.muted(c.email()));
        info.add(Box.createVerticalStrut(6));
        info.add(UI.label("Beanify Gold Üye", 12.5f, Font.BOLD, ACCENT));
        card.add(info, BorderLayout.CENTER);

        JPanel pts = UI.vbox();
        pts.setPreferredSize(new Dimension(300, 90));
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
        hist.add(UI.label("Sipariş Geçmişi", 15, Font.BOLD, TEXT), BorderLayout.NORTH);
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setBackground(SURFACE);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(380);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(SURFACE);
        hist.add(sp, BorderLayout.CENTER);

        JPanel center = UI.transparent(new BorderLayout(0, 16));
        center.add(card, BorderLayout.NORTH);
        center.add(hist, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        OrderService.get().addListener(o -> onShow());
        onShow();
    }

    @Override
    public void onShow() {
        Customer c = Customer.current();
        points.setText(c.points() + " ★");
        int toNext = Customer.REWARD_THRESHOLD - (c.points() % Customer.REWARD_THRESHOLD);
        progress.setValue(c.points() % Customer.REWARD_THRESHOLD);
        reward.setText("Ücretsiz kahveye " + toNext + " puan kaldı");
        model.setRowCount(0);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm");
        for (Order o : OrderService.get().customerOrders()) {
            model.addRow(new Object[]{"#" + o.number(), o.productNames(), Theme.money(o.total()),
                    o.paymentName(), o.status().label(), o.createdAt().format(f)});
        }
    }
}
