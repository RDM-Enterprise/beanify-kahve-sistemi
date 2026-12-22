package com.rdm.coffeejava.ui.pages;

import com.rdm.coffeejava.model.CartItem;
import com.rdm.coffeejava.model.Order;
import com.rdm.coffeejava.model.OrderStatus;
import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.service.AppSettings;
import com.rdm.coffeejava.service.AuthService;
import com.rdm.coffeejava.service.OrderService;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.MainFrame;
import com.rdm.coffeejava.ui.Theme;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.UI.RoundedPanel;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import static com.rdm.coffeejava.ui.Theme.*;

/** Sipariş Takip ekranı (BSR kodlu kullanıcılar için aktif barista kuyruğuyla birlikte). */
public class TrackingPage extends JPanel implements MainFrame.Refreshable {
    private final MainFrame nav;
    private final JLabel pageTitle = UI.title("Sipariş Takip");
    private final RoundedPanel top = new RoundedPanel(new BorderLayout(20, 0), SURFACE, 18);
    private final BaristaPage.QueuePanel queuePanel = new BaristaPage.QueuePanel("Barista Sipariş Kuyruğu (Aktif)");

    public TrackingPage(MainFrame nav) {
        super(new BorderLayout(0, 16));
        this.nav = nav;
        setBackground(BG);
        setBorder(UI.pad(20, 24, 20, 24));

        add(pageTitle, BorderLayout.NORTH);

        JPanel center = UI.transparent(new BorderLayout(0, 16));
        top.setBorderColor(BORDER);
        top.setBorder(UI.pad(18, 20, 18, 20));
        center.add(top, BorderLayout.NORTH);
        center.add(queuePanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        AuthService.get().addListener(this::onShow);
        OrderService.get().addListener(o -> onShow());
        onShow();
    }

    @Override
    public void onShow() {
        User current = AuthService.get().currentUser();
        boolean isBarista = current != null && current.canAccessBaristaPanel();
        pageTitle.setText(isBarista ? "Sipariş Takip & Barista" : "Sipariş Takip");
        queuePanel.setVisible(isBarista);

        top.removeAll();
        Optional<Order> opt = OrderService.get().latestCustomerOrder();
        if (opt.isEmpty()) {
            JPanel empty = UI.vbox();
            UI.addRow(empty, UI.label("Henüz aktif bir siparişiniz yok", 16, Font.BOLD, TEXT), 6);
            UI.addRow(empty, UI.muted("Menüden kahvenizi seçin, özelleştirin ve siparişinizi buradan takip edin."), 14);
            JButton go = UI.primary("Menüye Git");
            go.addActionListener(e -> nav.go(MainFrame.Page.MENU));
            JPanel w = UI.flow(FlowLayout.LEFT, 0);
            w.add(go);
            UI.addRow(empty, w, 0);
            top.add(empty, BorderLayout.CENTER);
        } else {
            Order o = opt.get();
            JPanel content = UI.vbox();

            JPanel headRow = UI.transparent(new BorderLayout());
            headRow.add(UI.label("Sipariş Takip — " + o.status().label(), 17, Font.BOLD, TEXT), BorderLayout.WEST);
            RoundedPanel noBadge = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 8, 2), ACCENT_SOFT, 999);
            noBadge.setBorderColor(ACCENT);
            noBadge.setBorder(UI.pad(3, 10, 3, 10));
            noBadge.add(UI.label("Sipariş #" + o.number(), 13, Font.BOLD, ACCENT));
            headRow.add(noBadge, BorderLayout.EAST);
            UI.addRow(content, headRow, 12);

            UI.addRow(content, buildStatusSteps(o.status()), 12);

            String eta = o.status().isFinal() ? "Teslim edildi — afiyet olsun!"
                    : o.estimatedMinutes() == 0 ? "Siparişiniz tezgahta hazır!" : "Tahmini Süre: " + o.estimatedMinutes() + " dk";
            JLabel etaL = UI.label(eta, 14, Font.BOLD, ACCENT);
            etaL.setIcon(Icons.of(Icons.Type.CLOCK, 15, ACCENT));
            UI.addRow(content, etaL, 10);

            StringBuilder sb = new StringBuilder("<html>");
            for (CartItem i : o.items()) {
                sb.append("• ").append(i.quantity()).append("x <b>").append(i.config().item().name()).append("</b> ")
                        .append(String.join(", ", i.beverage().tags())).append("<br>");
            }
            String branchText = (o.branch() == null || o.branch().isBlank()) ? AppSettings.get().branch() : o.branch();
            sb.append("<font color='").append(hex(MUTED)).append("'>")
                    .append(branchText).append("  •  ").append(o.paymentName()).append("  •  ")
                    .append(o.createdAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))).append("  •  Toplam ")
                    .append(Theme.money(o.total())).append("</font></html>");
            UI.addRow(content, UI.label(sb.toString(), 12.5f, Font.PLAIN, TEXT), 0);
            top.add(content, BorderLayout.CENTER);
        }
        top.revalidate();
        top.repaint();
    }

    /** Standart Swing & FlatLaf bileşenleriyle 4 adımlı sipariş durumu göstergesi. */
    private static JComponent buildStatusSteps(OrderStatus current) {
        OrderStatus[] steps = OrderStatus.values();
        int cur = current.ordinal();

        JPanel wrap = UI.transparent(new BorderLayout(0, 8));
        JProgressBar bar = new JProgressBar(0, steps.length - 1);
        bar.setValue(cur);
        bar.setPreferredSize(new Dimension(100, 8));
        bar.putClientProperty("FlatLaf.style", "foreground:" + hex(ACCENT) + "; background:" + hex(SURFACE_3) + "; arc:999");
        wrap.add(bar, BorderLayout.NORTH);

        JPanel row = UI.transparent(new GridLayout(1, steps.length, 10, 0));
        for (int i = 0; i < steps.length; i++) {
            boolean done = i < cur || current.isFinal();
            boolean active = i == cur && !current.isFinal();

            RoundedPanel stepCard = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 6, 4),
                    (done || active) ? ACCENT_SOFT : SURFACE_2, 12);
            stepCard.setBorderColor((done || active) ? ACCENT : BORDER);
            stepCard.setBorder(UI.pad(6, 8, 6, 8));

            Color fg = active ? ACCENT : (done ? TEXT : MUTED);
            Icons.Type iconType = done ? Icons.Type.CHECK : (active ? Icons.Type.CUP : Icons.Type.CLOCK);
            JLabel lbl = UI.label(steps[i].label(), 12.5f, (done || active) ? Font.BOLD : Font.PLAIN, fg);
            lbl.setIcon(Icons.of(iconType, 15, done || active ? ACCENT : MUTED));
            stepCard.add(lbl);
            row.add(stepCard);
        }
        wrap.add(row, BorderLayout.CENTER);
        return wrap;
    }
}
