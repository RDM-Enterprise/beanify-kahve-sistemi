package com.rdm.coffeejava.ui.pages;

import com.rdm.coffeejava.model.CartItem;
import com.rdm.coffeejava.model.Order;
import com.rdm.coffeejava.service.AppSettings;
import com.rdm.coffeejava.service.OrderService;
import com.rdm.coffeejava.ui.*;
import com.rdm.coffeejava.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import static com.rdm.coffeejava.ui.Theme.*;

/** Sipariş Takip & Barista ekranı. */
public class TrackingPage extends JPanel implements Refreshable {
    private final Navigator nav;
    private final JPanel top = new RoundedPanel(new BorderLayout(20, 0), SURFACE, 18);
    private final StatusStepper stepper = new StatusStepper();
    private final QrView qr = new QrView(120);

    public TrackingPage(Navigator nav) {
        super(new BorderLayout(0, 16));
        this.nav = nav;
        setBackground(BG);
        setBorder(UI.pad(20, 24, 20, 24));

        JLabel t = UI.title("Sipariş Takip & Barista");
        add(t, BorderLayout.NORTH);

        JPanel center = UI.transparent(new BorderLayout(0, 16));
        ((RoundedPanel) top).setBorderColor(BORDER);
        top.setBorder(UI.pad(18, 20, 18, 20));
        center.add(top, BorderLayout.NORTH);
        center.add(new BaristaQueuePanel("Barista Sipariş Kuyruğu (Aktif)"), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        OrderService.get().addListener(o -> onShow());
        onShow();
    }

    @Override
    public void onShow() {
        top.removeAll();
        Optional<Order> opt = OrderService.get().latestCustomerOrder();
        if (opt.isEmpty()) {
            JPanel empty = UI.vbox();
            UI.addRow(empty, UI.label("Henüz aktif bir siparişiniz yok", 16, Font.BOLD, TEXT), 6);
            UI.addRow(empty, UI.muted("Menüden kahvenizi seçin, özelleştirin ve siparişinizi buradan takip edin."), 14);
            JButton go = UI.primary("Menüye Git");
            go.addActionListener(e -> nav.go(Navigator.Page.MENU));
            JPanel w = UI.flow(FlowLayout.LEFT, 0);
            w.add(go);
            UI.addRow(empty, w, 0);
            top.add(empty, BorderLayout.CENTER);
        } else {
            Order o = opt.get();
            JPanel left = UI.vbox();
            UI.addRow(left, UI.label("Sipariş Takip (#" + o.number() + ") - " + o.status().label(), 17, Font.BOLD, TEXT), 10);
            stepper.setStatus(o.status());
            stepper.setAlignmentX(LEFT_ALIGNMENT);
            left.add(stepper);
            left.add(Box.createVerticalStrut(8));
            String eta = o.status().isFinal() ? "Teslim edildi — afiyet olsun!"
                    : o.estimatedMinutes() == 0 ? "Siparişiniz tezgahta hazır!" : "Tahmini Süre: " + o.estimatedMinutes() + " dk";
            JLabel etaL = UI.label(eta, 14, Font.BOLD, ACCENT);
            etaL.setIcon(Icons.of(Icons.Type.CLOCK, 15, ACCENT));
            UI.addRow(left, etaL, 10);
            StringBuilder sb = new StringBuilder("<html>");
            for (CartItem i : o.items()) {
                sb.append("• ").append(i.quantity()).append("x <b>").append(i.config().item().name()).append("</b> ")
                        .append(String.join(", ", i.beverage().tags())).append("<br>");
            }
            sb.append("<font color='").append(hex(MUTED)).append("'>")
                    .append(AppSettings.get().branch()).append("  •  ").append(o.paymentName()).append("  •  ")
                    .append(o.createdAt().format(DateTimeFormatter.ofPattern("HH:mm"))).append("  •  Toplam ")
                    .append(Theme.money(o.total())).append("</font></html>");
            UI.addRow(left, UI.label(sb.toString(), 12.5f, Font.PLAIN, TEXT), 0);
            top.add(left, BorderLayout.CENTER);

            JPanel qrBox = UI.vbox();
            qr.setPayload("COFFEEJAVA-" + o.number());
            qr.setAlignmentX(CENTER_ALIGNMENT);
            qrBox.add(qr);
            qrBox.add(Box.createVerticalStrut(6));
            JLabel cap = UI.muted("Teslimde okutun");
            cap.setAlignmentX(CENTER_ALIGNMENT);
            qrBox.add(cap);
            top.add(qrBox, BorderLayout.EAST);
        }
        top.revalidate();
        top.repaint();
    }
}
