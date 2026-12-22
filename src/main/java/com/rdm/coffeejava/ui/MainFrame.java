package com.rdm.coffeejava.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.rdm.coffeejava.model.CartItem;
import com.rdm.coffeejava.model.MenuItem;
import com.rdm.coffeejava.model.Order;
import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.service.AppSettings;
import com.rdm.coffeejava.service.AuthResult;
import com.rdm.coffeejava.service.AuthService;
import com.rdm.coffeejava.service.OrderService;
import com.rdm.coffeejava.ui.UI.Avatar;
import com.rdm.coffeejava.ui.UI.LogoView;
import com.rdm.coffeejava.ui.UI.RoundedPanel;
import com.rdm.coffeejava.ui.UI.Toast;
import com.rdm.coffeejava.ui.pages.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.Map;

import static com.rdm.coffeejava.ui.Theme.*;

/** Ana pencere: sol yan menü, Giriş/Kayıt ekranı (AUTH) ve uygulama sayfaları (APP) geçişlerini yönetir. */
public class MainFrame extends JFrame {
    public enum Page { MENU, CUSTOMIZE, CHECKOUT, TRACKING, PROFILE, BARISTA, SETTINGS }

    /** Gösterilmeden önce verisini yenilemek isteyen sayfalar. */
    public interface Refreshable {
        void onShow();
    }

    private static final String VIEW_AUTH = "AUTH";
    private static final String VIEW_APP = "APP";

    private final CardLayout rootCards = new CardLayout();
    private final JPanel root = new JPanel(rootCards);
    private final AuthPage authPage;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final CustomizePage customizePage;
    private final Map<Page, JComponent> pages = new EnumMap<>(Page.class);

    // Yan menü bileşenleri
    private final JPanel navList = UI.transparent(new GridLayout(0, 1, 0, 6));
    private final Map<Page, JToggleButton> navButtons = new EnumMap<>(Page.class);
    private final ButtonGroup navGroup = new ButtonGroup();
    private final Avatar sidebarAvatar = new Avatar(AuthService.get().currentUser(), 36);
    private final JLabel sidebarName = UI.label("", 13, Font.BOLD, TEXT);
    private final JLabel sidebarPoints = UI.label("", 11.5f, Font.PLAIN, MUTED);

    public MainFrame() {
        super("Coffee Java - Kahve Sipariş Sistemi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        var appLogo = ImageAssets.load("brand/logo.png");
        if (appLogo != null) setIconImage(appLogo);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        authPage = new AuthPage(this::onAuthenticated);
        customizePage = new CustomizePage(this);
        content.setBackground(BG);

        register(Page.MENU, new MenuPage(this));
        register(Page.CUSTOMIZE, customizePage);
        register(Page.CHECKOUT, new CheckoutPage(this));
        register(Page.TRACKING, new TrackingPage(this));
        register(Page.BARISTA, new BaristaPage());
        register(Page.PROFILE, new ProfilePage(this));
        register(Page.SETTINGS, new SettingsPage(this));

        JPanel appShell = new JPanel(new BorderLayout());
        appShell.setBackground(BG);
        appShell.add(buildSidebar(), BorderLayout.WEST);
        appShell.add(content, BorderLayout.CENTER);

        root.setBackground(BG);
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

        refreshSidebarUser();
        AuthService.get().addListener(this::refreshSidebarUser);
        OrderService.get().addListener(o -> {
            refreshSidebarUser();
            notifyCustomer(o);
        });

        // Başka bir pencereden data/orders.json güncellenirse canlı olarak senkronize et
        new Timer(1500, e -> {
            if (AuthService.get().isLoggedIn()) {
                OrderService.get().syncFromDisk();
            }
        }).start();
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(SIDEBAR);
        side.setPreferredSize(new Dimension(212, 0));
        side.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER), UI.pad(22, 14, 16, 14)));

        JPanel brand = UI.vbox();
        LogoView logo = new LogoView(52);
        logo.setAlignmentX(CENTER_ALIGNMENT);
        brand.add(logo);
        brand.add(Box.createVerticalStrut(8));
        JLabel name = UI.label("Coffee Java", 20, Font.BOLD, TEXT);
        name.setAlignmentX(CENTER_ALIGNMENT);
        brand.add(name);
        JLabel tag = UI.label("Good Coffee, Good Mood.", 11, Font.ITALIC, MUTED);
        tag.setAlignmentX(CENTER_ALIGNMENT);
        brand.add(tag);
        brand.add(Box.createVerticalStrut(26));

        addNav(navList, Page.MENU, "Sipariş Ver", Icons.Type.CUP);
        addNav(navList, Page.TRACKING, "Sipariş Takip", Icons.Type.CLOCK);
        addNav(navList, Page.PROFILE, "Profilim", Icons.Type.USER);
        addNav(navList, Page.BARISTA, "Barista Paneli", Icons.Type.BARISTA);
        addNav(navList, Page.SETTINGS, "Ayarlar", Icons.Type.GEAR);
        updateBaristaNavVisibility(AuthService.get().currentUser());

        JPanel top = UI.transparent(new BorderLayout());
        top.add(brand, BorderLayout.NORTH);
        top.add(navList, BorderLayout.CENTER);
        side.add(top, BorderLayout.NORTH);

        RoundedPanel userCard = new RoundedPanel(new BorderLayout(10, 0), SURFACE, 14);
        userCard.setBorder(UI.pad(10, 10, 10, 10));
        userCard.add(sidebarAvatar, BorderLayout.WEST);
        JPanel info = UI.vbox();
        info.add(sidebarName);
        info.add(sidebarPoints);
        userCard.add(info, BorderLayout.CENTER);
        userCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        userCard.setToolTipText("Profil sayfasına git");
        userCard.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { go(Page.PROFILE); }
        });

        JButton logout = UI.link("Çıkış Yap", MUTED);
        logout.setIcon(Icons.of(Icons.Type.LOGOUT, 15, MUTED));
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setToolTipText("Oturumu kapat ve giriş ekranına dön");
        logout.addActionListener(e -> logout());

        JPanel bottom = UI.transparent(new BorderLayout(0, 8));
        bottom.add(userCard, BorderLayout.CENTER);
        bottom.add(logout, BorderLayout.SOUTH);
        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }

    private void addNav(JPanel list, Page page, String text, Icons.Type icon) {
        JToggleButton b = new JToggleButton(text);
        b.setIcon(Icons.of(icon, 17, MUTED));
        b.setSelectedIcon(Icons.of(icon, 17, ACCENT));
        b.setIconTextGap(12);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.putClientProperty(FlatClientProperties.STYLE, "arc:12; borderWidth:0; focusWidth:0; innerFocusWidth:0;"
                + " background:" + hex(SIDEBAR) + "; hoverBackground:" + hex(SURFACE)
                + "; selectedBackground:" + hex(ACCENT_SOFT) + "; selectedForeground:" + hex(ACCENT)
                + "; foreground:" + hex(TEXT) + "; margin:10,14,10,14; font:+1");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> go(page));
        navGroup.add(b);
        navButtons.put(page, b);
        list.add(b);
    }

    private void refreshSidebarUser() {
        User u = AuthService.get().currentUser();
        sidebarAvatar.setUser(u);
        sidebarName.setText(u != null ? u.name() : "Misafir");
        sidebarPoints.setText("Puan: " + (u != null ? u.points() : 0) + " ★");
        updateBaristaNavVisibility(u);
    }

    /** Barista Paneli sekmesini yalnızca kodu BSR ile başlayan kullanıcılara gösterir. */
    private void updateBaristaNavVisibility(User u) {
        JToggleButton baristaBtn = navButtons.get(Page.BARISTA);
        if (baristaBtn == null) return;
        boolean allowed = u != null && u.canAccessBaristaPanel();
        boolean present = baristaBtn.getParent() == navList;
        if (allowed && !present) {
            int settingsIdx = navList.getComponentZOrder(navButtons.get(Page.SETTINGS));
            if (settingsIdx >= 0) {
                navList.add(baristaBtn, settingsIdx);
            } else {
                navList.add(baristaBtn);
            }
            navList.revalidate();
            navList.repaint();
        } else if (!allowed && present) {
            navList.remove(baristaBtn);
            navList.revalidate();
            navList.repaint();
        }
    }

    private void onAuthenticated(User user, String welcomeMessage) {
        updateBaristaNavVisibility(user);
        rootCards.show(root, VIEW_APP);
        go(user.canAccessBaristaPanel() ? Page.BARISTA : Page.MENU);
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

    public void go(Page page) {
        if (!AuthService.get().isLoggedIn()) {
            rootCards.show(root, VIEW_AUTH);
            return;
        }
        User current = AuthService.get().currentUser();
        if (page == Page.BARISTA && (current == null || !current.canAccessBaristaPanel())) {
            toast("Yetkisiz Erişim", "Barista Paneline yalnızca BSR kodlu kullanıcılar ulaşabilir.");
            page = Page.MENU;
        }
        rootCards.show(root, VIEW_APP);
        OrderService.get().syncFromDisk();
        JComponent c = pages.get(page);
        if (c instanceof Refreshable r) r.onShow();
        cards.show(content, page.name());

        Page key = (page == Page.CUSTOMIZE || page == Page.CHECKOUT) ? Page.MENU : page;
        JToggleButton b = navButtons.get(key);
        if (b != null) b.setSelected(true);
    }

    public void customize(MenuItem item) {
        customizePage.open(item);
        go(Page.CUSTOMIZE);
    }

    public void edit(CartItem item) {
        customizePage.edit(item);
        go(Page.CUSTOMIZE);
    }

    public void toast(String title, String message) {
        Toast.show(this, title, message);
    }

    public void logout() {
        AuthService.get().logout();
        authPage.prepareForShow();
        rootCards.show(root, VIEW_AUTH);
    }

    /** Aktif kullanıcı hesabını onay alarak kalıcı olarak siler ve giriş ekranına döner. */
    public void deleteAccount() {
        User u = AuthService.get().currentUser();
        if (u == null) return;
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "<html><b>" + u.name() + " (" + u.email() + ")</b> hesabınızı kalıcı olarak silmek istediğinize emin misiniz?<br><br>"
                        + "Bu işlem geri alınamaz; hesap bilgileriniz ve tüm sipariş geçmişiniz silinecektir.</html>",
                "Hesabı Sil",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        OrderService.get().removeOrdersForUser(u);
        AuthResult res = AuthService.get().deleteCurrentAccount();
        if (!res.success()) {
            JOptionPane.showMessageDialog(this, res.message(), "Silme Hatası", JOptionPane.ERROR_MESSAGE);
            return;
        }
        authPage.prepareForShow();
        rootCards.show(root, VIEW_AUTH);
        JOptionPane.showMessageDialog(this,
                "Hesabınız ve sipariş geçmişiniz kalıcı olarak silindi.",
                "Hesap Silindi",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
