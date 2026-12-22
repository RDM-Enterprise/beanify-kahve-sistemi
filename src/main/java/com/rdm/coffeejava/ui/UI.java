package com.rdm.coffeejava.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.rdm.coffeejava.model.MenuItem;
import com.rdm.coffeejava.model.User;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.function.IntConsumer;

import static com.rdm.coffeejava.ui.Theme.*;

/** Ortak bileşen fabrikası ve temel görsel arayüz bileşenleri. */
public final class UI {
    private UI() {}

    public static JLabel label(String text, float size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        return l;
    }

    public static JLabel title(String text) { return label(text, 20, Font.BOLD, TEXT); }
    public static JLabel section(String text) { return label(text, 14, Font.BOLD, TEXT); }
    public static JLabel muted(String text) { return label(text, 12, Font.PLAIN, MUTED); }

    private static String base(String bg, String fg, String hover, String border) {
        return "arc:14; background:" + bg + "; foreground:" + fg + "; hoverBackground:" + hover
                + "; borderColor:" + border + "; focusWidth:0; innerFocusWidth:0;";
    }

    public static JButton primary(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base(hex(ACCENT), hex(BG), hex(ACCENT_HOVER), hex(ACCENT))
                + " pressedBackground:#CC8A3A; borderWidth:0; font:bold; margin:9,18,9,18");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton secondary(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base(hex(SURFACE_2), hex(TEXT), hex(SURFACE_3), hex(BORDER))
                + " margin:5,12,5,12");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton danger(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base("#3A2420", hex(DANGER), "#4A2C26", "#5A3329")
                + " margin:5,12,5,12");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton link(String text, Color color) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        b.putClientProperty(FlatClientProperties.STYLE, "foreground:" + hex(color)
                + "; hoverBackground:" + hex(SURFACE_2) + "; focusWidth:0; margin:4,6,4,6");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Küçük kare −/+ butonları. */
    public static JButton small(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base(hex(SURFACE_2), hex(TEXT), hex(SURFACE_3), hex(BORDER))
                + " arc:10; margin:1,7,1,7; font:bold");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton round(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base(hex(ACCENT), hex(BG), hex(ACCENT_HOVER), hex(ACCENT))
                + " arc:999; borderWidth:0; margin:2,7,2,7; font:bold +2");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JToggleButton chip(String text) {
        JToggleButton b = new JToggleButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, base(hex(SURFACE), hex(TEXT), hex(SURFACE_2), hex(BORDER))
                + " arc:999; selectedBackground:" + hex(ACCENT) + "; selectedForeground:" + hex(BG) + "; margin:6,14,6,14");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Seçim kartı (boyut, süt, ödeme yöntemi). */
    public static JToggleButton tile(String text) {
        JToggleButton b = new JToggleButton(text);
        Runnable syncStyle = () -> {
            String border = b.isSelected() ? hex(ACCENT) : hex(BORDER);
            String bw = b.isSelected() ? "1.5" : "1";
            b.putClientProperty(FlatClientProperties.STYLE, base(hex(SURFACE_2), hex(TEXT), hex(SURFACE_3), border)
                    + " arc:12; borderWidth:" + bw
                    + "; selectedBackground:" + hex(ACCENT_SOFT) + "; selectedForeground:" + hex(ACCENT)
                    + "; margin:6,10,6,10");
        };
        syncStyle.run();
        b.addItemListener(e -> syncStyle.run());
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JPanel transparent(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    public static JPanel vbox() {
        JPanel p = transparent(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    public static JPanel flow(int align, int hgap) {
        return transparent(new FlowLayout(align, hgap, 0));
    }

    public static Border pad(int t, int l, int b, int r) { return BorderFactory.createEmptyBorder(t, l, b, r); }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

    /** Sol ve sağ etiketli özet satırı. */
    public static JPanel summaryRow(JLabel left, JLabel right) {
        JPanel p = transparent(new BorderLayout());
        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    public static JComponent separator() {
        JPanel s = new JPanel();
        s.setBackground(BORDER);
        s.setPreferredSize(new Dimension(10, 1));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    /** BoxLayout içinde sola hizalı ve dikeyde esnemeyen bileşen ekler. */
    public static void addRow(JPanel box, JComponent c, int gapAfter) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        box.add(c);
        if (gapAfter > 0) box.add(Box.createVerticalStrut(gapAfter));
    }

    // --- Birleştirilmiş Ortak Görsel Bileşenler ---

    /** Yuvarlak köşeli, isteğe bağlı kenarlıklı panel. */
    public static class RoundedPanel extends JPanel {
        private Color fill;
        private Color borderColor;
        private final int arc;

        public RoundedPanel(LayoutManager layout, Color fill, int arc) {
            super(layout);
            this.fill = fill;
            this.arc = arc;
            setOpaque(false);
        }

        public void setFill(Color c) { fill = c; repaint(); }
        public void setBorderColor(Color c) { borderColor = c; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D r = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, arc, arc);
            if (fill != null) { g2.setColor(fill); g2.fill(r); }
            if (borderColor != null) { g2.setColor(borderColor); g2.setStroke(new BasicStroke(1.2f)); g2.draw(r); }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Ürün fotoğrafını {@code images/coffees/} altındaki hazır dosyadan yuvarlak köşeli olarak gösterir. */
    public static class CoffeeImage extends JComponent {
        private MenuItem item;
        private final int arc;

        public CoffeeImage(MenuItem item, int w, int h, int arc) {
            this.item = item;
            this.arc = arc;
            setPreferredSize(new Dimension(w, h));
            setMinimumSize(new Dimension(w, h));
        }

        public void setItem(MenuItem item) {
            this.item = item;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            BufferedImage raw = ImageAssets.coffee(item);
            if (raw != null) {
                double scale = ImageAssets.deviceScale(g2);
                int pw = Math.max(1, (int) Math.round(w * scale));
                int ph = Math.max(1, (int) Math.round(h * scale));
                int parc = (int) Math.round(arc * scale);
                String key = "coffee:" + (item != null ? item.id() + ":" + item.image() : "default");
                BufferedImage cropped = ImageAssets.coverRounded(key, raw, pw, ph, parc, false);
                if (cropped != null) {
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2.drawImage(cropped, 0, 0, w, h, null);
                }
            } else {
                g2.setColor(SURFACE_2);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
            }
            g2.dispose();
        }
    }

    /** {@code images/brand/logo.png} dosyasından marka logosunu gösterir. */
    public static class LogoView extends JComponent {
        private static final String LOGO_PATH = "brand/logo.png";

        public LogoView(int size) {
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            int s = Math.min(getWidth(), getHeight());
            if (s <= 0) return;
            BufferedImage raw = ImageAssets.load(LOGO_PATH);
            if (raw == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            double scale = ImageAssets.deviceScale(g2);
            int ps = Math.max(1, (int) Math.round(s * scale));
            int arc = (int) Math.round(ps * 0.28);
            BufferedImage img = ImageAssets.coverRounded("brand:logo", raw, ps, ps, arc, false);
            if (img != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(img, (getWidth() - s) / 2, (getHeight() - s) / 2, s, s, null);
            }
            g2.dispose();
        }
    }

    /** Kullanıcının özel görselini veya hazır {@code brand/avatar.png} görselini yuvarlak gösterir. */
    public static class Avatar extends JComponent {
        private static final String DEFAULT_AVATAR = "brand/avatar.png";
        private String imagePath = DEFAULT_AVATAR;

        public Avatar(User user, int size) {
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setUser(user);
        }

        public void setUser(User user) {
            this.imagePath = (user != null && user.avatar() != null && !user.avatar().isBlank())
                    ? user.avatar()
                    : DEFAULT_AVATAR;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            int s = Math.min(getWidth(), getHeight());
            if (s <= 0) return;
            BufferedImage raw = ImageAssets.load(imagePath);
            if (raw == null) raw = ImageAssets.load(DEFAULT_AVATAR);
            if (raw == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            double scale = ImageAssets.deviceScale(g2);
            int ps = Math.max(1, (int) Math.round(s * scale));
            BufferedImage img = ImageAssets.coverRounded("avatar:" + imagePath, raw, ps, ps, ps, true);
            if (img != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(img, 0, 0, s, s, null);
            }
            g2.dispose();
        }
    }

    /** Küçük yuvarlak etiket ("Orta Boy", "Yulaf Sütü"...). */
    public static class TagChip extends JLabel {
        public TagChip(String text) {
            super(text);
            setFont(Theme.font(Font.PLAIN, 11f));
            setForeground(TEXT);
            setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D r = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.setColor(SURFACE_3);
            g2.fill(r);
            g2.setColor(BORDER);
            g2.draw(r);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** − adet + kontrolü. */
    public static class QtyStepper extends JPanel {
        public QtyStepper(int value, IntConsumer onChange) {
            super(new FlowLayout(FlowLayout.LEFT, 4, 0));
            setOpaque(false);
            JButton minus = small("−");
            JButton plus = small("+");
            JLabel v = label(String.valueOf(value), 13, Font.BOLD, TEXT);
            v.setHorizontalAlignment(SwingConstants.CENTER);
            v.setPreferredSize(new Dimension(22, 22));
            minus.setEnabled(value > 1);
            minus.addActionListener(e -> onChange.accept(value - 1));
            plus.addActionListener(e -> onChange.accept(value + 1));
            add(minus);
            add(v);
            add(plus);
        }
    }

    /** Pencerenin altında kısa süre görünen bildirim. */
    public static final class Toast {
        private static JComponent current;

        private Toast() {}

        public static void show(JFrame frame, String title, String message) {
            JLayeredPane lp = frame.getLayeredPane();
            if (current != null) lp.remove(current);

            RoundedPanel p = new RoundedPanel(new BorderLayout(12, 0), new Color(0x3A2C21), 16);
            p.setBorderColor(ACCENT);
            p.setBorder(pad(12, 16, 12, 18));
            JLabel icon = new JLabel(Icons.of(Icons.Type.CUP, 22, ACCENT));
            p.add(icon, BorderLayout.WEST);
            JPanel text = vbox();
            text.add(label(title, 13.5f, Font.BOLD, TEXT));
            if (message != null && !message.isBlank()) text.add(label(message, 12, Font.PLAIN, MUTED));
            p.add(text, BorderLayout.CENTER);

            Dimension d = p.getPreferredSize();
            int x = (lp.getWidth() - d.width) / 2 + 100;
            int y = lp.getHeight() - d.height - 36;
            p.setBounds(x, y, d.width, d.height);
            lp.add(p, JLayeredPane.POPUP_LAYER);
            lp.revalidate();
            lp.repaint();
            current = p;

            Timer t = new Timer(3200, e -> {
                lp.remove(p);
                if (current == p) current = null;
                lp.repaint();
            });
            t.setRepeats(false);
            t.start();
        }
    }

    /** Satır sonunda alt satıra geçen FlowLayout (etiketler için). */
    public static class WrapFlow extends FlowLayout {
        public WrapFlow(int gap) { this(FlowLayout.LEFT, gap); }
        public WrapFlow(int align, int gap) { super(align, gap, gap); }

        @Override public Dimension preferredLayoutSize(Container target) { return layoutSize(target, true); }

        @Override public Dimension minimumLayoutSize(Container target) {
            Dimension d = layoutSize(target, false);
            d.width -= getHgap() + 1;
            return d;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                Container c = target;
                while (targetWidth == 0 && c.getParent() != null) {
                    c = c.getParent();
                    targetWidth = c.getSize().width;
                }
                if (targetWidth == 0) targetWidth = 280;
                Insets in = target.getInsets();
                int maxWidth = Math.max(80, targetWidth - (in.left + in.right + getHgap() * 2));
                Dimension dim = new Dimension(0, 0);
                int rowW = 0, rowH = 0;
                for (Component m : target.getComponents()) {
                    if (!m.isVisible()) continue;
                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    if (rowW > 0 && rowW + getHgap() + d.width > maxWidth) {
                        dim.width = Math.max(dim.width, rowW);
                        dim.height += rowH + getVgap();
                        rowW = 0;
                        rowH = 0;
                    }
                    rowW += (rowW == 0 ? 0 : getHgap()) + d.width;
                    rowH = Math.max(rowH, d.height);
                }
                dim.width = Math.max(dim.width, rowW);
                dim.height += rowH;
                dim.width += in.left + in.right + getHgap() * 2;
                dim.height += in.top + in.bottom + getVgap() * 2;
                return dim;
            }
        }
    }
}
