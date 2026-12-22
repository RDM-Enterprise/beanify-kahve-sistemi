package com.rdm.coffeejava.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.service.AuthService;
import com.rdm.coffeejava.service.OrderService;
import com.rdm.coffeejava.ui.Navigator.Page;
import com.rdm.coffeejava.ui.components.Avatar;
import com.rdm.coffeejava.ui.components.LogoView;
import com.rdm.coffeejava.ui.components.RoundedPanel;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

import static com.rdm.coffeejava.ui.Theme.*;

public class Sidebar extends JPanel {
    private final Map<Page, JToggleButton> buttons = new EnumMap<>(Page.class);
    private final ButtonGroup group = new ButtonGroup();
    private final Avatar avatar = new Avatar(AuthService.get().currentUser(), 36);
    private final JLabel nameLabel = UI.label("", 13, Font.BOLD, TEXT);
    private final JLabel pointsLabel = UI.label("", 11.5f, Font.PLAIN, MUTED);

    public Sidebar(Navigator nav) {
        super(new BorderLayout());
        setBackground(SIDEBAR);
        setPreferredSize(new Dimension(212, 0));
        setBorder(BorderFactory.createCompoundBorder(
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

        JPanel navList = UI.transparent(new GridLayout(0, 1, 0, 6));
        addNav(navList, nav, Page.MENU, "Sipariş Ver", Icons.Type.CUP);
        addNav(navList, nav, Page.TRACKING, "Sipariş Takip", Icons.Type.CLOCK);
        addNav(navList, nav, Page.PROFILE, "Profilim", Icons.Type.USER);
        addNav(navList, nav, Page.BARISTA, "Barista Paneli", Icons.Type.BARISTA);
        addNav(navList, nav, Page.SETTINGS, "Ayarlar", Icons.Type.GEAR);

        JPanel top = UI.transparent(new BorderLayout());
        top.add(brand, BorderLayout.NORTH);
        top.add(navList, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        RoundedPanel userCard = new RoundedPanel(new BorderLayout(10, 0), SURFACE, 14);
        userCard.setBorder(UI.pad(10, 10, 10, 10));
        userCard.add(avatar, BorderLayout.WEST);
        JPanel info = UI.vbox();
        info.add(nameLabel);
        info.add(pointsLabel);
        userCard.add(info, BorderLayout.CENTER);
        userCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        userCard.setToolTipText("Profil sayfasına git");
        userCard.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { nav.go(Page.PROFILE); }
        });

        JButton logout = UI.link("Çıkış Yap", MUTED);
        logout.setIcon(Icons.of(Icons.Type.LOGOUT, 15, MUTED));
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setToolTipText("Oturumu kapat ve giriş ekranına dön");
        logout.addActionListener(e -> nav.logout());

        JPanel bottom = UI.transparent(new BorderLayout(0, 8));
        bottom.add(userCard, BorderLayout.CENTER);
        bottom.add(logout, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        refreshUser();
        AuthService.get().addListener(this::refreshUser);
        OrderService.get().addListener(o -> refreshUser());
    }

    private void addNav(JPanel list, Navigator nav, Page page, String text, Icons.Type icon) {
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
        b.addActionListener(e -> nav.go(page));
        group.add(b);
        buttons.put(page, b);
        list.add(b);
    }

    public void select(Page page) {
        Page key = (page == Page.CUSTOMIZE || page == Page.CHECKOUT) ? Page.MENU : page;
        JToggleButton b = buttons.get(key);
        if (b != null) b.setSelected(true);
    }

    private void refreshUser() {
        User u = AuthService.get().currentUser();
        avatar.setUser(u);
        nameLabel.setText(u != null ? u.name() : "Misafir");
        pointsLabel.setText("Puan: " + (u != null ? u.points() : 0) + " ★");
    }
}
