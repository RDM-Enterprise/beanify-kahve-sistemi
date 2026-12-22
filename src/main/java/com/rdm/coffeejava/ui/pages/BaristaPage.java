package com.rdm.coffeejava.ui.pages;

import com.rdm.coffeejava.model.Order;
import com.rdm.coffeejava.model.OrderStatus;
import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.service.AppSettings;
import com.rdm.coffeejava.service.AuthService;
import com.rdm.coffeejava.service.OrderService;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.MainFrame;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.UI.RoundedPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static com.rdm.coffeejava.ui.Theme.*;

/** Barista Paneli: istatistikler ve ortak aktif sipariş kuyruğu. */
public class BaristaPage extends JPanel implements MainFrame.Refreshable {
    private final JLabel[] stats = new JLabel[4];
    private final JCheckBox auto = new JCheckBox("Otomatik barista simülasyonu");

    public BaristaPage() {
        super(new BorderLayout(0, 16));
        setBackground(BG);
        setBorder(UI.pad(20, 24, 20, 24));

        JPanel head = UI.transparent(new BorderLayout());
        head.add(UI.title("Barista Paneli"), BorderLayout.WEST);
        auto.setOpaque(false);
        auto.addActionListener(e -> AppSettings.get().setAutoBarista(auto.isSelected()));
        head.add(auto, BorderLayout.EAST);

        JPanel statRow = UI.transparent(new GridLayout(1, 4, 14, 0));
        String[] names = {"Bekleyen", "Hazırlanıyor", "Hazır Bekliyor", "Teslim Edildi"};
        Color[] colors = {MUTED, ACCENT, SUCCESS, TEXT};
        for (int i = 0; i < 4; i++) {
            RoundedPanel card = new RoundedPanel(new BorderLayout(0, 4), SURFACE, 16);
            card.setBorderColor(BORDER);
            card.setBorder(UI.pad(14, 16, 14, 16));
            card.add(UI.muted(names[i]), BorderLayout.NORTH);
            stats[i] = UI.label("0", 28, Font.BOLD, colors[i]);
            card.add(stats[i], BorderLayout.CENTER);
            statRow.add(card);
        }
        JPanel north = UI.transparent(new BorderLayout(0, 16));
        north.add(head, BorderLayout.NORTH);
        north.add(statRow, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        add(new QueuePanel("Aktif Sipariş Kuyruğu"), BorderLayout.CENTER);

        OrderService.get().addListener(o -> onShow());
        AppSettings.get().addListener(() -> auto.setSelected(AppSettings.get().autoBarista()));
        onShow();
    }

    @Override
    public void onShow() {
        OrderService s = OrderService.get();
        OrderStatus[] st = OrderStatus.values();
        for (int i = 0; i < 4; i++) stats[i].setText(String.valueOf(s.countBy(st[i])));
        auto.setSelected(AppSettings.get().autoBarista());
    }

    /** Aktif barista kuyruğu (takip ekranı ve barista panelinde ortak). */
    public static final class QueuePanel extends RoundedPanel {
        private final JPanel list = UI.vbox();

        public QueuePanel(String titleText) {
            super(new BorderLayout(0, 12), SURFACE, 18);
            setBorderColor(BORDER);
            setBorder(UI.pad(16, 18, 16, 18));
            add(UI.label(titleText, 15, Font.BOLD, TEXT), BorderLayout.NORTH);
            JPanel holder = UI.transparent(new BorderLayout());
            holder.add(list, BorderLayout.NORTH);
            add(UI.scroll(holder), BorderLayout.CENTER);
            OrderService.get().addListener(o -> refresh());
            AuthService.get().addListener(this::refresh);
            refresh();
        }

        public void refresh() {
            list.removeAll();
            List<Order> queue = OrderService.get().activeQueue();
            Integer mine = OrderService.get().latestCustomerOrder().map(Order::number).orElse(null);
            if (queue.isEmpty()) {
                UI.addRow(list, UI.muted("Kuyrukta bekleyen sipariş yok."), 0);
            }
            for (Order o : queue) UI.addRow(list, row(o, mine != null && mine == o.number()), 8);
            list.revalidate();
            list.repaint();
        }

        private JComponent row(Order o, boolean highlight) {
            RoundedPanel p = new RoundedPanel(new BorderLayout(12, 0), highlight ? ACCENT_SOFT : SURFACE_2, 12);
            if (highlight) p.setBorderColor(ACCENT);
            p.setBorder(UI.pad(9, 14, 9, 10));
            String who = o.customerName().isBlank() ? "" : " (" + escape(o.customerName()) + ")";
            JLabel text = UI.label("<html><b>#" + o.number() + who + ":</b> " + escape(o.summary()) + " - <font color='"
                    + hex(statusColor(o)) + "'>" + o.status().shortLabel() + "</font></html>", 13, Font.PLAIN, TEXT);
            p.add(text, BorderLayout.CENTER);

            JPanel right = UI.flow(FlowLayout.RIGHT, 10);
            JLabel time = UI.label(o.estimatedMinutes() > 0 ? o.estimatedMinutes() + " dk" : "Hazır", 12.5f, Font.PLAIN, ACCENT);
            time.setIcon(Icons.of(Icons.Type.CLOCK, 13, ACCENT));
            right.add(time);
            User current = AuthService.get().currentUser();
            if (current != null && current.canAccessBaristaPanel()) {
                JButton action = highlight || o.status().ordinal() > 0
                        ? UI.primary(o.status().actionLabel())
                        : UI.secondary(o.status().actionLabel());
                action.putClientProperty("JButton.buttonType", null);
                action.addActionListener(e -> OrderService.get().advance(o));
                right.add(action);
            }
            p.add(right, BorderLayout.EAST);
            return p;
        }

        private static Color statusColor(Order o) {
            return switch (o.status()) {
                case RECEIVED -> MUTED;
                case PREPARING -> ACCENT;
                case READY, DELIVERED -> SUCCESS;
            };
        }

        private static String escape(String s) {
            return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }
}
