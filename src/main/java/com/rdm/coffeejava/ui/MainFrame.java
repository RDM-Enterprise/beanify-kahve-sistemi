package com.rdm.coffeejava.ui;

import com.rdm.coffeejava.model.CartItem;
import com.rdm.coffeejava.model.MenuItem;
import com.rdm.coffeejava.model.Order;
import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.model.UserRole;
import com.rdm.coffeejava.service.AppSettings;
import com.rdm.coffeejava.service.AuthService;
import com.rdm.coffeejava.service.OrderService;
import com.rdm.coffeejava.ui.components.Toast;
import com.rdm.coffeejava.ui.pages.*;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

/** Ana pencere: Giriş/Kayıt ekranı (AUTH) ile ana uygulama (APP) arasında geçiş yapar. */
public class MainFrame extends JFrame implements Navigator {
    private static final String VIEW_AUTH = "AUTH";
    private static final String VIEW_APP = "APP";

    private final CardLayout rootCards = new CardLayout();
    private final JPanel root = new JPanel(rootCards);
    private final AuthPage authPage;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Sidebar sidebar;
    private final CustomizePage customizePage;
    private final Map<Page, JComponent> pages = new EnumMap<>(Page.class);
    private int baristaTick = 0;

    public MainFrame() {
        super("Coffee Java - Kahve Sipariş Sistemi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        var appLogo = ImageAssets.load("brand/logo.png");
        if (appLogo != null) setIconImage(appLogo);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        authPage = new AuthPage(this::onAuthenticated);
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

        JPanel appShell = new JPanel(new BorderLayout());
        appShell.setBackground(Theme.BG);
        appShell.add(sidebar, BorderLayout.WEST);
        appShell.add(content, BorderLayout.CENTER);

        root.setBackground(Theme.BG);
        root.add(authPage, VIEW_AUTH);
        root.add(appShell, VIEW_APP);
        add(root, BorderLayout.CENTER);

        setSize(1360, 850);
        setMinimumSize(new Dimension(1180, 740));
        setLocationRelativeTo(null);

        if (AuthService.get().isLoggedIn()) {
            rootCards.show(root, VIEW_APP);
            go(Page.MENU);
        } else {
            rootCards.show(root, VIEW_AUTH);
        }

        // Barista simülasyonu: ayarlanan aralıkla en eski siparişi ilerletir.
        new Timer(1000, e -> {
            if (!AuthService.get().isLoggedIn()) return;
            AppSettings s = AppSettings.get();
            if (!s.autoBarista()) { baristaTick = 0; return; }
            if (++baristaTick >= s.baristaSeconds()) {
                baristaTick = 0;
                OrderService.get().advanceOldest();
            }
        }).start();

        OrderService.get().addListener(this::notifyCustomer);
    }

    private void onAuthenticated(User user, String welcomeMessage) {
        rootCards.show(root, VIEW_APP);
        go(user.role() == UserRole.BARISTA ? Page.BARISTA : Page.MENU);
        SwingUtilities.invokeLater(() -> toast(welcomeMessage,
                user.membershipTier() + "  •  Puan: " + user.points() + " ★"));
    }

    public AuthPage authPage() { return authPage; }

    private void register(Page page, JComponent comp) {
        pages.put(page, comp);
        content.add(comp, page.name());
    }

    private void notifyCustomer(Order o) {
        if (!AuthService.get().isLoggedIn()) return;
        if (!o.belongsTo(AuthService.get().currentUser()) || !AppSettings.get().notifications()) return;
        switch (o.status()) {
            case RECEIVED -> toast("Siparişiniz alındı (#" + o.number() + ")", "Baristamız birazdan hazırlamaya başlayacak.");
            case PREPARING -> toast("Siparişiniz hazırlanıyor...", "Birazdan hazır olacak!");
            case READY -> toast("Siparişiniz hazır!", "#" + o.number() + " tezgahta sizi bekliyor.");
            case DELIVERED -> toast("Afiyet olsun!", "#" + o.number() + " teslim edildi.");
        }
    }

    @Override
    public void go(Page page) {
        if (!AuthService.get().isLoggedIn()) {
            rootCards.show(root, VIEW_AUTH);
            return;
        }
        rootCards.show(root, VIEW_APP);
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

    @Override
    public void logout() {
        AuthService.get().logout();
        authPage.prepareForShow();
        rootCards.show(root, VIEW_AUTH);
    }
}
