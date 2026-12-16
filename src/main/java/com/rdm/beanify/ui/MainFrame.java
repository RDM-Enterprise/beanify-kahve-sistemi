package com.rdm.beanify.ui;

import com.rdm.beanify.model.CartItem;
import com.rdm.beanify.model.MenuItem;
import com.rdm.beanify.model.Order;
import com.rdm.beanify.service.AppSettings;
import com.rdm.beanify.service.OrderService;
import com.rdm.beanify.ui.components.Toast;
import com.rdm.beanify.ui.pages.*;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

/** Ana pencere: sol menü + CardLayout ile sayfalar. */
public class MainFrame extends JFrame implements Navigator {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Sidebar sidebar;
    private final CustomizePage customizePage;
    private final Map<Page, JComponent> pages = new EnumMap<>(Page.class);
    private int baristaTick = 0;

    public MainFrame() {
        super("Beanify - Kahve Sipariş Sistemi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        var appLogo = ImageAssets.load("brand/logo.png");
        if (appLogo != null) setIconImage(appLogo);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        sidebar = new Sidebar(this);
        customizePage = new CustomizePage(this);
        content.setBackground(Theme.BG);

        register(Page.MENU, new MenuPage(this));
        register(Page.CUSTOMIZE, customizePage);
        register(Page.CHECKOUT, new CheckoutPage(this));
        register(Page.TRACKING, new TrackingPage(this));
        register(Page.BARISTA, new BaristaPage(this));
        register(Page.PROFILE, new ProfilePage(this));
        register(Page.SETTINGS, new SettingsPage(this));

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setSize(1360, 850);
        setMinimumSize(new Dimension(1180, 740));
        setLocationRelativeTo(null);
        go(Page.MENU);

        // Barista simülasyonu: ayarlanan aralıkla en eski siparişi ilerletir.
        new Timer(1000, e -> {
            AppSettings s = AppSettings.get();
            if (!s.autoBarista()) { baristaTick = 0; return; }
            if (++baristaTick >= s.baristaSeconds()) {
                baristaTick = 0;
                OrderService.get().advanceOldest();
            }
        }).start();

        OrderService.get().addListener(this::notifyCustomer);
    }

    private void register(Page page, JComponent comp) {
        pages.put(page, comp);
        content.add(comp, page.name());
    }

    private void notifyCustomer(Order o) {
        if (!o.isCustomerOrder() || !AppSettings.get().notifications()) return;
        switch (o.status()) {
            case RECEIVED -> toast("Siparişiniz alındı (#" + o.number() + ")", "Baristamız birazdan hazırlamaya başlayacak.");
            case PREPARING -> toast("Siparişiniz hazırlanıyor...", "Birazdan hazır olacak!");
            case READY -> toast("Siparişiniz hazır!", "#" + o.number() + " tezgahta sizi bekliyor.");
            case DELIVERED -> toast("Afiyet olsun!", "#" + o.number() + " teslim edildi.");
        }
    }

    @Override
    public void go(Page page) {
        JComponent c = pages.get(page);
        if (c instanceof Refreshable r) r.onShow();
        cards.show(content, page.name());
        sidebar.select(page);
    }

    @Override
    public void customize(MenuItem item) {
        customizePage.open(item);
        go(Page.CUSTOMIZE);
    }

    @Override
    public void edit(CartItem item) {
        customizePage.edit(item);
        go(Page.CUSTOMIZE);
    }

    @Override
    public void toast(String title, String message) {
        Toast.show(this, title, message);
    }
}
