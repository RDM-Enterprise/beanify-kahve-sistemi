package com.rdm.beanify.ui.pages;

import com.rdm.beanify.model.CoffeeConfig;
import com.rdm.beanify.model.MenuItem;
import com.rdm.beanify.service.Cart;
import com.rdm.beanify.ui.Navigator;
import com.rdm.beanify.ui.Theme;
import com.rdm.beanify.ui.UI;
import com.rdm.beanify.ui.components.CoffeeImage;
import com.rdm.beanify.ui.components.RoundedPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static com.rdm.beanify.ui.Theme.*;

/** Menüdeki ürün kartı. Karta tıklayınca özelleştirme, "+" ile hızlı ekleme. */
public class ProductCard extends RoundedPanel {
    public ProductCard(MenuItem item, Navigator nav) {
        super(new BorderLayout(0, 8), SURFACE, 18);
        setBorder(UI.pad(8, 8, 10, 8));
        setBorderColor(BORDER);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(item.description() + " — özelleştirmek için tıklayın");

        CoffeeImage img = new CoffeeImage(item, 170, 140, 14);
        add(img, BorderLayout.CENTER);

        JPanel info = UI.transparent(new BorderLayout(6, 2));
        info.setBorder(UI.pad(0, 4, 0, 2));
        JPanel text = UI.vbox();
        text.add(UI.label(item.name(), 14, Font.BOLD, TEXT));
        text.add(Box.createVerticalStrut(2));
        text.add(UI.label(Theme.moneyShort(item.basePrice()), 13, Font.BOLD, ACCENT));
        info.add(text, BorderLayout.CENTER);

        JButton add = UI.round("+");
        add.setToolTipText("Standart olarak sepete ekle");
        add.addActionListener(e -> {
            Cart.get().add(CoffeeConfig.defaultFor(item), 1);
            nav.toast(item.name() + " sepete eklendi", "Orta boy, standart tarif.");
        });
        JPanel btnWrap = UI.transparent(new GridBagLayout());
        btnWrap.add(add);
        info.add(btnWrap, BorderLayout.EAST);
        add(info, BorderLayout.SOUTH);

        MouseAdapter ma = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { nav.customize(item); }
            @Override public void mouseEntered(MouseEvent e) { setBorderColor(ACCENT); }
            @Override public void mouseExited(MouseEvent e) {
                if (!contains(SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), ProductCard.this)))
                    setBorderColor(BORDER);
            }
        };
        addMouseListener(ma);
        img.addMouseListener(ma);
    }
}
