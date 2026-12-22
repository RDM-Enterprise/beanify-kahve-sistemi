package com.rdm.coffeejava.ui.pages;

import com.rdm.coffeejava.model.CartItem;
import com.rdm.coffeejava.service.Cart;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.Navigator;
import com.rdm.coffeejava.ui.Theme;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.components.CoffeeImage;
import com.rdm.coffeejava.ui.components.QtyStepper;
import com.rdm.coffeejava.ui.components.RoundedPanel;

import javax.swing.*;
import java.awt.*;

import static com.rdm.coffeejava.ui.Theme.*;

/** Menü sayfasının sağındaki mini sepet. */
public class CartPanel extends RoundedPanel {
    private final Navigator nav;
    private final JLabel header = UI.label("", 16, Font.BOLD, TEXT);
    private final JPanel list = UI.vbox();
    private final JLabel subtotal = UI.label("", 13, Font.PLAIN, TEXT);
    private final JLabel extras = UI.label("", 13, Font.PLAIN, TEXT);
    private final JLabel total = UI.label("", 20, Font.BOLD, ACCENT);
    private final JButton checkout = UI.primary("Siparişi Tamamla");

    public CartPanel(Navigator nav) {
        super(new BorderLayout(0, 12), SURFACE, 18);
        this.nav = nav;
        setBorderColor(BORDER);
        setBorder(UI.pad(16, 16, 16, 16));
        setPreferredSize(new Dimension(324, 0));

        JPanel head = UI.transparent(new BorderLayout());
        header.setIcon(Icons.of(Icons.Type.CART, 18, ACCENT));
        header.setIconTextGap(8);
        head.add(header, BorderLayout.WEST);
        JButton clear = UI.link("Temizle", DANGER);
        clear.setIcon(Icons.of(Icons.Type.TRASH, 13, DANGER));
        clear.addActionListener(e -> Cart.get().clear());
        head.add(clear, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        JPanel listHolder = UI.transparent(new BorderLayout());
        listHolder.add(list, BorderLayout.NORTH);
        add(UI.scroll(listHolder), BorderLayout.CENTER);

        JPanel foot = UI.vbox();
        UI.addRow(foot, UI.separator(), 10);
        UI.addRow(foot, UI.summaryRow(UI.label("Ara Toplam", 13, Font.PLAIN, MUTED), subtotal), 6);
        UI.addRow(foot, UI.summaryRow(UI.label("Ekstra Ücretler", 13, Font.PLAIN, MUTED), extras), 10);
        UI.addRow(foot, UI.separator(), 10);
        UI.addRow(foot, UI.summaryRow(UI.label("Toplam", 16, Font.BOLD, TEXT), total), 12);
        checkout.setIcon(Icons.of(Icons.Type.ARROW, 15, BG));
        checkout.setHorizontalTextPosition(SwingConstants.LEFT);
        checkout.addActionListener(e -> nav.go(Navigator.Page.CHECKOUT));
        UI.addRow(foot, checkout, 0);
        add(foot, BorderLayout.SOUTH);

        Cart.get().addListener(this::refresh);
        refresh();
    }

    private void refresh() {
        Cart cart = Cart.get();
        header.setText("Sepetim (" + cart.count() + ")");
        list.removeAll();
        if (cart.isEmpty()) {
            JLabel empty = UI.muted("<html><div style='text-align:center'>Sepetiniz boş.<br>Menüden bir kahve seçin.</div></html>");
            empty.setBorder(UI.pad(30, 40, 0, 0));
            list.add(empty);
        }
        for (CartItem item : cart.items()) {
            UI.addRow(list, row(item), 8);
        }
        subtotal.setText(Theme.moneyShort(cart.baseTotal()));
        extras.setText(Theme.moneyShort(cart.extrasTotal()));
        total.setText(Theme.moneyShort(cart.subtotal()));
        checkout.setEnabled(!cart.isEmpty());
        list.revalidate();
        list.repaint();
    }

    private JComponent row(CartItem item) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(10, 0), SURFACE_2, 14);
        p.setBorder(UI.pad(8, 8, 8, 8));
        p.add(new CoffeeImage(item.config().item(), 50, 50, 10), BorderLayout.WEST);

        JPanel mid = UI.vbox();
        mid.add(UI.label(item.config().item().name(), 13, Font.BOLD, TEXT));
        String tags = String.join(" • ", item.beverage().tags());
        JLabel t = UI.label("<html><div style='width:108px'>" + tags + "</div></html>", 10.5f, Font.PLAIN, MUTED);
        mid.add(t);
        mid.add(Box.createVerticalStrut(4));
        QtyStepper qty = new QtyStepper(item.quantity(), q -> Cart.get().setQuantity(item, q));
        qty.setAlignmentX(LEFT_ALIGNMENT);
        mid.add(qty);
        for (Component c : mid.getComponents()) ((JComponent) c).setAlignmentX(LEFT_ALIGNMENT);
        p.add(mid, BorderLayout.CENTER);

        JPanel right = UI.transparent(new BorderLayout());
        JButton remove = UI.link("", MUTED);
        remove.setIcon(Icons.of(Icons.Type.CLOSE, 12, MUTED));
        remove.setToolTipText("Kaldır");
        remove.addActionListener(e -> Cart.get().remove(item));
        JPanel rTop = UI.transparent(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rTop.add(remove);
        right.add(rTop, BorderLayout.NORTH);
        JLabel linePrice = UI.label(Theme.moneyShort(item.lineTotal()), 13.5f, Font.BOLD, TEXT);
        linePrice.setHorizontalAlignment(SwingConstants.RIGHT);
        right.add(linePrice, BorderLayout.SOUTH);
        p.add(right, BorderLayout.EAST);

        p.setToolTipText("Özelleştirmeyi düzenlemek için tıklayın");
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { nav.edit(item); }
        });
        return p;
    }
}
