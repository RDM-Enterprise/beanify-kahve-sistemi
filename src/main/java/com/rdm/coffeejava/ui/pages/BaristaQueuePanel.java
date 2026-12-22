package com.rdm.coffeejava.ui.pages;

import com.rdm.coffeejava.model.Order;
import com.rdm.coffeejava.service.OrderService;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.components.RoundedPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static com.rdm.coffeejava.ui.Theme.*;

/** Aktif barista kuyruğu (takip ekranı ve barista panelinde ortak). */
public class BaristaQueuePanel extends RoundedPanel {
    private final JPanel list = UI.vbox();
    private final JLabel title;

    public BaristaQueuePanel(String titleText) {
        super(new BorderLayout(0, 12), SURFACE, 18);
        setBorderColor(BORDER);
        setBorder(UI.pad(16, 18, 16, 18));
        title = UI.label(titleText, 15, Font.BOLD, TEXT);
        add(title, BorderLayout.NORTH);
        JPanel holder = UI.transparent(new BorderLayout());
        holder.add(list, BorderLayout.NORTH);
        add(UI.scroll(holder), BorderLayout.CENTER);
        OrderService.get().addListener(o -> refresh());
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
        JButton action = highlight || o.status().ordinal() > 0 ? UI.primary(o.status().actionLabel()) : UI.secondary(o.status().actionLabel());
        action.putClientProperty("JButton.buttonType", null);
        action.addActionListener(e -> OrderService.get().advance(o));
        right.add(action);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private static java.awt.Color statusColor(Order o) {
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
