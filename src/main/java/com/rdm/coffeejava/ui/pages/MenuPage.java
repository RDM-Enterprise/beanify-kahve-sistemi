package com.rdm.coffeejava.ui.pages;

import com.formdev.flatlaf.FlatClientProperties;
import com.rdm.coffeejava.model.CartItem;
import com.rdm.coffeejava.model.Category;
import com.rdm.coffeejava.model.CoffeeConfig;
import com.rdm.coffeejava.model.MenuItem;
import com.rdm.coffeejava.service.AppSettings;
import com.rdm.coffeejava.service.Cart;
import com.rdm.coffeejava.service.MenuRepository;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.MainFrame;
import com.rdm.coffeejava.ui.Theme;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.UI.CoffeeImage;
import com.rdm.coffeejava.ui.UI.QtyStepper;
import com.rdm.coffeejava.ui.UI.RoundedPanel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static com.rdm.coffeejava.ui.Theme.*;

/** Ana sayfa, menü kataloğu (ürün kartları) ve sağdaki mini sepet paneli. */
public class MenuPage extends JPanel {
    private final MainFrame nav;
    private final JTextField search = new JTextField();
    private final GridLayout gridLayout = new GridLayout(0, 4, 14, 14);
    private final JPanel grid = UI.transparent(gridLayout);
    private Category category = Category.ALL;

    public MenuPage(MainFrame nav) {
        super(new BorderLayout(16, 0));
        this.nav = nav;
        setBackground(BG);
        setBorder(UI.pad(18, 22, 18, 18));

        JPanel center = UI.transparent(new BorderLayout(0, 14));
        center.add(topBar(), BorderLayout.NORTH);

        JPanel catalog = UI.transparent(new BorderLayout(0, 14));
        catalog.add(chips(), BorderLayout.NORTH);
        JPanel gridHolder = UI.transparent(new BorderLayout());
        gridHolder.add(grid, BorderLayout.NORTH);
        JScrollPane sp = UI.scroll(gridHolder);
        sp.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                int cols = Math.max(2, (sp.getViewport().getWidth() + 14) / 200);
                if (cols != gridLayout.getColumns()) { gridLayout.setColumns(cols); grid.revalidate(); }
            }
        });
        catalog.add(sp, BorderLayout.CENTER);
        center.add(catalog, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
        add(new CartPanel(), BorderLayout.EAST);
        refreshGrid();
    }

    private JComponent topBar() {
        JPanel bar = UI.transparent(new BorderLayout(12, 0));
        search.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Kahve ara...");
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of(Icons.Type.SEARCH, 15, MUTED));
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        search.putClientProperty(FlatClientProperties.STYLE, "arc:999; margin:6,10,6,10");
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshGrid(); }
            public void removeUpdate(DocumentEvent e) { refreshGrid(); }
            public void changedUpdate(DocumentEvent e) { refreshGrid(); }
        });
        bar.add(search, BorderLayout.CENTER);

        JPanel right = UI.flow(FlowLayout.RIGHT, 10);
        JComboBox<String> branch = new JComboBox<>(AppSettings.BRANCHES.toArray(String[]::new));
        branch.setSelectedItem(AppSettings.get().branch());
        branch.putClientProperty(FlatClientProperties.STYLE, "arc:999");
        branch.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                JLabel c = (JLabel) super.getListCellRendererComponent(l, v, i, s, f);
                c.setIcon(Icons.of(Icons.Type.PIN, 14, ACCENT));
                c.setIconTextGap(8);
                return c;
            }
        });
        branch.addActionListener(e -> AppSettings.get().setBranch((String) branch.getSelectedItem()));
        AppSettings.get().addListener(() -> {
            if (!AppSettings.get().branch().equals(branch.getSelectedItem())) branch.setSelectedItem(AppSettings.get().branch());
        });
        right.add(branch);

        RoundedPanel open = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 6, 0), new Color(0x2E3A26), 999);
        open.setBorder(UI.pad(6, 10, 6, 12));
        open.add(UI.label("●", 11, Font.PLAIN, SUCCESS));
        open.add(UI.label("Açık", 12.5f, Font.BOLD, SUCCESS));
        right.add(open);

        JButton bell = UI.secondary("");
        bell.setIcon(Icons.of(Icons.Type.BELL, 16, TEXT));
        bell.setToolTipText("Bildirimler");
        bell.addActionListener(e -> nav.toast("Bildirim yok", "Siparişlerinizle ilgili güncellemeler burada görünür."));
        right.add(bell);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JComponent chips() {
        JPanel p = UI.flow(FlowLayout.LEFT, 8);
        ButtonGroup g = new ButtonGroup();
        for (Category c : Category.values()) {
            JToggleButton b = UI.chip(c.label());
            b.setSelected(c == category);
            b.addActionListener(e -> { category = c; refreshGrid(); });
            g.add(b);
            p.add(b);
        }
        return p;
    }

    private void refreshGrid() {
        grid.removeAll();
        var items = MenuRepository.filter(category, search.getText());
        for (MenuItem item : items) grid.add(new ProductCard(item));
        if (items.isEmpty()) grid.add(UI.muted("Aramanızla eşleşen kahve bulunamadı."));
        grid.revalidate();
        grid.repaint();
    }

    /** Menüdeki ürün kartı. Karta tıklayınca özelleştirme, "+" ile hızlı ekleme. */
    private final class ProductCard extends RoundedPanel {
        ProductCard(MenuItem item) {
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

    /** Menü sayfasının sağındaki mini sepet. */
    private final class CartPanel extends RoundedPanel {
        private final JLabel header = UI.label("", 16, Font.BOLD, TEXT);
        private final JPanel list = UI.vbox();
        private final JLabel subtotal = UI.label("", 13, Font.PLAIN, TEXT);
        private final JLabel extras = UI.label("", 13, Font.PLAIN, TEXT);
        private final JLabel total = UI.label("", 20, Font.BOLD, ACCENT);
        private final JButton checkout = UI.primary("Siparişi Tamamla");

        CartPanel() {
            super(new BorderLayout(0, 12), SURFACE, 18);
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
            checkout.addActionListener(e -> nav.go(MainFrame.Page.CHECKOUT));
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
            mid.add(UI.label("<html><div style='width:108px'>" + tags + "</div></html>", 10.5f, Font.PLAIN, MUTED));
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
            p.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { nav.edit(item); }
            });
            return p;
        }
    }
}
