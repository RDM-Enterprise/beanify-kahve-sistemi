package com.rdm.beanify.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.rdm.beanify.model.Customer;
import com.rdm.beanify.service.OrderService;
import com.rdm.beanify.ui.Navigator.Page;
import com.rdm.beanify.ui.components.Avatar;
import com.rdm.beanify.ui.components.LogoView;
import com.rdm.beanify.ui.components.RoundedPanel;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

import static com.rdm.beanify.ui.Theme.*;

public class Sidebar extends JPanel {
    private final Map<Page, JToggleButton> buttons = new EnumMap<>(Page.class);
    private final ButtonGroup group = new ButtonGroup();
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
        JLabel name = UI.label("Beanify", 22, Font.BOLD, TEXT);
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

        Customer c = Customer.current();
        RoundedPanel user = new RoundedPanel(new BorderLayout(10, 0), SURFACE, 14);
        user.setBorder(UI.pad(10, 10, 10, 10));
        user.add(new Avatar(c.initials(), 36), BorderLayout.WEST);
        JPanel info = UI.vbox();
        info.add(UI.label(c.name(), 13, Font.BOLD, TEXT));
        info.add(pointsLabel);
        user.add(info, BorderLayout.CENTER);

        JButton logout = UI.link("Çıkış Yap", MUTED);
        logout.setIcon(Icons.of(Icons.Type.LOGOUT, 15, MUTED));
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "Uygulamadan çıkmak istiyor musunuz?", "Çıkış",
                    JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) System.exit(0);
        });

        JPanel bottom = UI.transparent(new BorderLayout(0, 8));
        bottom.add(user, BorderLayout.CENTER);
        bottom.add(logout, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        refreshUser();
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
        pointsLabel.setText("Puan: " + Customer.current().points() + " ★");
    }
}
