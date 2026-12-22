package com.rdm.coffeejava.ui.pages;

import com.formdev.flatlaf.FlatClientProperties;
import com.rdm.coffeejava.model.Category;
import com.rdm.coffeejava.model.MenuItem;
import com.rdm.coffeejava.service.AppSettings;
import com.rdm.coffeejava.service.MenuRepository;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.Navigator;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.components.RoundedPanel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import static com.rdm.coffeejava.ui.Theme.*;

/** Ana sayfa & menü kataloğu. */
public class MenuPage extends JPanel {
    private final Navigator nav;
    private final JTextField search = new JTextField();
    private final GridLayout gridLayout = new GridLayout(0, 4, 14, 14);
    private final JPanel grid = UI.transparent(gridLayout);
    private Category category = Category.ALL;

    public MenuPage(Navigator nav) {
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
        add(new CartPanel(nav), BorderLayout.EAST);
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
        JLabel dot = UI.label("●", 11, Font.PLAIN, SUCCESS);
        open.add(dot);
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
        for (MenuItem item : items) grid.add(new ProductCard(item, nav));
        if (items.isEmpty()) grid.add(UI.muted("Aramanızla eşleşen kahve bulunamadı."));
        grid.revalidate();
        grid.repaint();
    }
}
