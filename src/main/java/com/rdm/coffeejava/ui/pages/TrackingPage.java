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
import com.rdm.coffeejava.ui.UI.WrapFlow;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.rdm.coffeejava.ui.Theme.*;

/**
 * Sipariş Takip ekranı.
 * Bu ekranda hem müşteri hem barista yalnızca sipariş durumunu takip edebilir; hiçbir değişiklik yapılamaz.
 */
public class TrackingPage extends JPanel implements MainFrame.Refreshable {
    private final MainFrame nav;
    private final JLabel pageTitle = UI.title("Sipariş Takip");
    private final RoundedPanel top = new RoundedPanel(new BorderLayout(20, 0), SURFACE, 18);
    private final BaristaPage.QueuePanel queuePanel;
    private Integer selectedOrderNumber;
    private String lastUserId;

    public TrackingPage(MainFrame nav) {
        super(new BorderLayout(0, 16));
        this.nav = nav;
        this.queuePanel = new BaristaPage.QueuePanel(
                "Aktif Sipariş Kuyruğu (Durum Takibi — İncelemek için siparişe tıklayın)",
                false,
                order -> {
                    this.selectedOrderNumber = order.number();
                    render();
                });

        setBackground(BG);
        setBorder(UI.pad(20, 24, 20, 24));

        add(pageTitle, BorderLayout.NORTH);

        JPanel center = UI.transparent(new BorderLayout(0, 16));
        top.setBorderColor(BORDER);
        top.setBorder(UI.pad(18, 20, 18, 20));
        center.add(top, BorderLayout.NORTH);
        center.add(queuePanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        AuthService.get().addListener(() -> {
            User u = AuthService.get().currentUser();
            String uid = u != null ? u.id() : null;
            if (uid == null || !uid.equals(lastUserId)) {
                lastUserId = uid;
                selectedOrderNumber = null;
            }
            render();
        });

        OrderService.get().addListener(updated -> {
            User u = AuthService.get().currentUser();
            if (updated != null && u != null) {
                if (u.canAccessBaristaPanel() || updated.belongsTo(u)) {
                    // Durumu yeni değişen veya yeni verilen siparişi üst panelde hemen göster
                    selectedOrderNumber = updated.number();
                }
            }
            render();
        });

        render();
    }

    @Override
    public void onShow() {
        OrderService.get().syncFromDisk();
        User u = AuthService.get().currentUser();
        if (u != null && selectedOrderNumber != null) {
            // Seçili sipariş artık teslim edilmişse ve sırada başka aktif sipariş varsa aktif siparişe geç
            Optional<Order> cur = OrderService.get().trackedOrder(selectedOrderNumber);
            boolean hasActive = u.canAccessBaristaPanel()
                    ? !OrderService.get().activeQueue().isEmpty()
                    : !OrderService.get().activeOrdersForUser(u).isEmpty();
            if (cur.isPresent() && cur.get().status().isFinal() && hasActive) {
                selectedOrderNumber = null;
            }
        }
        render();
    }

    private void render() {
        User current = AuthService.get().currentUser();
        boolean isBarista = current != null && current.canAccessBaristaPanel();
        queuePanel.setVisible(isBarista);

        top.removeAll();
        Optional<Order> opt = OrderService.get().trackedOrder(selectedOrderNumber);
        if (opt.isEmpty()) {
            queuePanel.setSelectedOrderNumber(null);
            JPanel empty = UI.vbox();
            UI.addRow(empty, UI.label("Henüz takip edilecek bir sipariş yok", 16, Font.BOLD, TEXT), 6);
            UI.addRow(empty, UI.muted("Menüden kahvenizi seçin, özelleştirin ve siparişinizi buradan canlı takip edin."), 14);
            JButton go = UI.primary("Menüye Git");
            go.addActionListener(e -> nav.go(MainFrame.Page.MENU));
            JPanel w = UI.flow(FlowLayout.LEFT, 0);
            w.add(go);
            UI.addRow(empty, w, 0);
            top.add(empty, BorderLayout.CENTER);
        } else {
            Order o = opt.get();
            queuePanel.setSelectedOrderNumber(o.number());
            JPanel content = UI.vbox();

            // Müşterinin birden fazla siparişi varsa aralarında geçiş yapabileceği sipariş seçici çipleri
            if (!isBarista && current != null) {
                List<Order> selectable = buildSelectableCustomerOrders(current, o);
                if (selectable.size() > 1) {
                    JPanel chips = UI.transparent(new WrapFlow(6));
                    ButtonGroup bg = new ButtonGroup();
                    for (Order item : selectable) {
                        JToggleButton chip = UI.chip("#" + item.number() + " • " + item.status().shortLabel());
                        chip.setSelected(item.number() == o.number());
                        chip.addActionListener(e -> {
                            selectedOrderNumber = item.number();
                            render();
                        });
                        bg.add(chip);
                        chips.add(chip);
                    }
                    UI.addRow(content, chips, 10);
                }
            }

            JPanel headRow = UI.transparent(new BorderLayout());
            headRow.add(UI.label("Sipariş Takip — " + o.status().label(), 17, Font.BOLD, TEXT), BorderLayout.WEST);

            String badgeText = "Sipariş #" + o.number()
                    + (isBarista && !o.customerName().isBlank() ? " • " + o.customerName() : "");
            RoundedPanel noBadge = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 8, 2), ACCENT_SOFT, 999);
            noBadge.setBorderColor(ACCENT);
            noBadge.setBorder(UI.pad(3, 10, 3, 10));
            noBadge.add(UI.label(badgeText, 13, Font.BOLD, ACCENT));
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
        revalidate();
        repaint();
    }

    /** Aktif siparişleri ve varsa son teslim edilen siparişi seçilebilir liste olarak hazırlar. */
    private static List<Order> buildSelectableCustomerOrders(User customer, Order currentTracked) {
        List<Order> active = OrderService.get().activeOrdersForUser(customer);
        List<Order> result = new ArrayList<>(active);
        List<Order> allMine = OrderService.get().ordersForUser(customer);
        for (Order o : allMine) {
            if (o.status().isFinal() && result.stream().noneMatch(x -> x.number() == o.number())) {
                result.add(o); // en son teslim edilen siparişi de ekle
                break;
            }
        }
        if (result.stream().noneMatch(x -> x.number() == currentTracked.number())) {
            result.add(currentTracked);
        }
        return result;
    }

    /** Standart Swing & FlatLaf bileşenleriyle 4 adımlı sipariş durumu göstergesi. */
    private static JComponent buildStatusSteps(OrderStatus current) {
        OrderStatus[] steps = OrderStatus.values();
        int cur = current.ordinal();

        JPanel wrap = UI.transparent(new BorderLayout(0, 8));
        JProgressBar bar = new JProgressBar(0, steps.length);
        bar.setValue(cur + 1);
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
