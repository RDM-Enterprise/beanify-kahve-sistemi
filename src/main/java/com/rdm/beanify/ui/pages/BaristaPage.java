package com.rdm.beanify.ui.pages;

import com.rdm.beanify.model.OrderStatus;
import com.rdm.beanify.service.AppSettings;
import com.rdm.beanify.service.OrderService;
import com.rdm.beanify.ui.Navigator;
import com.rdm.beanify.ui.Refreshable;
import com.rdm.beanify.ui.UI;
import com.rdm.beanify.ui.components.RoundedPanel;

import javax.swing.*;
import java.awt.*;

import static com.rdm.beanify.ui.Theme.*;

/** Barista Paneli: istatistikler + kuyruk yönetimi. */
public class BaristaPage extends JPanel implements Refreshable {
    private final JLabel[] stats = new JLabel[4];
    private final JCheckBox auto = new JCheckBox("Otomatik barista simülasyonu");

    public BaristaPage(Navigator nav) {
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

        add(new BaristaQueuePanel("Aktif Sipariş Kuyruğu"), BorderLayout.CENTER);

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
}
