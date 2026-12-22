package com.rdm.coffeejava.ui.pages;

import com.rdm.coffeejava.decorator.Beverage;
import com.rdm.coffeejava.decorator.BeverageFactory;
import com.rdm.coffeejava.decorator.ShotDecorator;
import com.rdm.coffeejava.model.*;
import com.rdm.coffeejava.model.MenuItem;
import com.rdm.coffeejava.service.Cart;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.MainFrame;
import com.rdm.coffeejava.ui.Theme;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.UI.CoffeeImage;
import com.rdm.coffeejava.ui.UI.RoundedPanel;
import com.rdm.coffeejava.ui.UI.TagChip;
import com.rdm.coffeejava.ui.UI.WrapFlow;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import static com.rdm.coffeejava.ui.Theme.*;

/** Kahve Özelleştirme Atölyesi (Core Feature). */
public class CustomizePage extends JPanel {
    private static final int PREVIEW_SIZE = 256;

    private final MainFrame nav;
    private final CoffeeImage previewImage = new CoffeeImage(null, PREVIEW_SIZE, PREVIEW_SIZE, 16);
    private final JLabel previewName = UI.label("", 17, Font.BOLD, TEXT);
    private final JLabel previewInfo = UI.muted("");
    private final JPanel previewTags = UI.transparent(new WrapFlow(FlowLayout.CENTER, 6));

    private final JLabel titleLabel = UI.title("");
    private final JLabel subtitle = UI.muted("");
    private final JLabel priceLabel = UI.label("", 24, Font.BOLD, ACCENT);
    private final JLabel kcalLabel = UI.label("", 13, Font.PLAIN, MUTED);
    private final JButton submit = UI.primary("");
    private final JPanel left = UI.vbox();
    private final JPanel right = UI.vbox();
    private final JLabel shotLabel = UI.label("", 13, Font.BOLD, TEXT);

    private CoffeeConfig.Builder builder;
    private CartItem editing;

    public CustomizePage(MainFrame nav) {
        super(new BorderLayout(0, 14));
        this.nav = nav;
        setBackground(BG);
        setBorder(UI.pad(18, 24, 20, 24));

        JPanel header = UI.vbox();
        JButton back = UI.link("Menüye Dön", MUTED);
        back.setIcon(Icons.of(Icons.Type.BACK, 14, MUTED));
        back.addActionListener(e -> nav.go(editing == null ? MainFrame.Page.MENU : MainFrame.Page.CHECKOUT));
        back.setAlignmentX(LEFT_ALIGNMENT);
        header.add(back);
        header.add(Box.createVerticalStrut(6));
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        header.add(titleLabel);
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        RoundedPanel body = new RoundedPanel(new GridBagLayout(), SURFACE, 18);
        body.setBorderColor(BORDER);
        body.setBorder(UI.pad(18, 20, 18, 20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.gridy = 0;
        gc.gridx = 0; gc.weightx = 0.33; body.add(wrapTop(left), gc);
        gc.gridx = 1; gc.weightx = 0.35; gc.insets = new Insets(0, 16, 0, 16); body.add(wrapTop(buildPreviewCard()), gc);
        gc.gridx = 2; gc.weightx = 0.32; gc.insets = new Insets(0, 0, 0, 0); body.add(wrapTop(right), gc);
        add(body, BorderLayout.CENTER);

        RoundedPanel footer = new RoundedPanel(new BorderLayout(), SURFACE_2, 16);
        footer.setBorder(UI.pad(12, 18, 12, 14));
        kcalLabel.setIcon(Icons.of(Icons.Type.STAR, 13, MUTED));
        footer.add(kcalLabel, BorderLayout.WEST);
        JPanel fr = UI.flow(FlowLayout.RIGHT, 18);
        fr.add(priceLabel);
        submit.setIcon(Icons.of(Icons.Type.CART, 16, BG));
        submit.setHorizontalTextPosition(SwingConstants.LEFT);
        submit.addActionListener(e -> submit());
        fr.add(submit);
        footer.add(fr, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    private JComponent buildPreviewCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), SURFACE_2, 16);
        card.setBorderColor(BORDER);
        card.setBorder(UI.pad(14, 16, 14, 16));

        // Fotoğraf üstte ve altta gereksiz boşluk bırakmadan, 1:1 orijinal oranında sabit boyutta ortalanır
        previewImage.setMaximumSize(new Dimension(PREVIEW_SIZE, PREVIEW_SIZE));
        JPanel imgHolder = UI.transparent(new FlowLayout(FlowLayout.CENTER, 0, 0));
        imgHolder.add(previewImage);
        card.add(imgHolder, BorderLayout.NORTH);

        JPanel details = UI.transparent(new BorderLayout(0, 8));
        JPanel titles = UI.vbox();
        previewName.setAlignmentX(CENTER_ALIGNMENT);
        previewInfo.setAlignmentX(CENTER_ALIGNMENT);
        titles.add(previewName);
        titles.add(Box.createVerticalStrut(3));
        titles.add(previewInfo);
        details.add(titles, BorderLayout.NORTH);

        JPanel tagsWrap = UI.transparent(new BorderLayout(0, 4));
        JLabel tagsTitle = UI.label("Seçilen Malzemeler", 12, Font.BOLD, MUTED);
        tagsTitle.setHorizontalAlignment(SwingConstants.CENTER);
        tagsWrap.add(tagsTitle, BorderLayout.NORTH);
        tagsWrap.add(previewTags, BorderLayout.CENTER);
        details.add(tagsWrap, BorderLayout.CENTER);

        previewTags.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                previewTags.revalidate();
            }
        });

        card.add(details, BorderLayout.CENTER);
        return card;
    }

    private static JComponent wrapTop(JComponent c) {
        JPanel p = UI.transparent(new BorderLayout());
        p.add(c, BorderLayout.NORTH);
        JScrollPane sp = UI.scroll(p);
        sp.setPreferredSize(new Dimension(280, 100));
        return sp;
    }

    public void open(MenuItem item) {
        editing = null;
        builder = CoffeeConfig.of(item);
        rebuild();
    }

    public void edit(CartItem item) {
        editing = item;
        builder = item.config().toBuilder();
        rebuild();
    }

    private void rebuild() {
        MenuItem item = builder.item();
        titleLabel.setText("Kahveni Kendine Göre Tasarla: " + item.name());
        subtitle.setText(item.description() + "  •  Başlangıç fiyatı " + Theme.moneyShort(item.basePrice()));
        previewImage.setItem(item);
        left.removeAll();
        right.removeAll();

        // --- Boyut ---
        UI.addRow(left, UI.section("Boyut Seçimi"), 8);
        JPanel sizes = UI.transparent(new GridLayout(1, 3, 10, 0));
        ButtonGroup sg = new ButtonGroup();
        for (Size s : Size.values()) {
            String extra = s.priceDelta() > 0 ? "+" + Theme.moneyShort(s.priceDelta()) : "Standart";
            JToggleButton t = UI.tile("<html><center><font size='2'>" + s.volume() + "</font><br><font size='5'><b>"
                    + s.code() + "</b></font><br><font size='2'>" + extra + "</font></center></html>");
            t.setPreferredSize(new Dimension(82, 82));
            t.setSelected(builder.size() == s);
            t.addActionListener(e -> { builder.size(s); update(); });
            sg.add(t);
            sizes.add(t);
        }
        UI.addRow(left, sizes, 18);

        // --- Süt ---
        UI.addRow(left, UI.section("Süt Seçeneği"), 8);
        JPanel milks = UI.transparent(new GridLayout(0, 2, 8, 8));
        ButtonGroup mg = new ButtonGroup();
        for (MilkType m : MilkType.values()) {
            String txt = m.label() + (m.price() > 0 ? "  (+" + Theme.moneyShort(m.price()) + ")" : "");
            JToggleButton t = UI.tile(txt);
            t.setSelected(builder.milk() == m);
            t.addActionListener(e -> { builder.milk(m); update(); });
            mg.add(t);
            milks.add(t);
        }
        UI.addRow(left, milks, 18);

        // --- Shot ---
        UI.addRow(left, UI.section(item.isMatcha() ? "Matcha Ölçüsü" : "Espresso Shot"), 4);
        UI.addRow(left, UI.muted("Ekstra her shot +" + Theme.moneyShort(ShotDecorator.PRICE_PER_SHOT)), 8);
        JPanel shots = UI.transparent(new BorderLayout(8, 0));
        JButton minus = UI.secondary("−");
        JButton plus = UI.secondary("+");
        minus.addActionListener(e -> { builder.shots(builder.shots() - 1); update(); });
        plus.addActionListener(e -> { builder.shots(builder.shots() + 1); update(); });
        RoundedPanel mid = new RoundedPanel(new GridBagLayout(), SURFACE_2, 12);
        mid.setBorderColor(BORDER);
        mid.setBorder(UI.pad(8, 8, 8, 8));
        mid.add(shotLabel);
        shots.add(minus, BorderLayout.WEST);
        shots.add(mid, BorderLayout.CENTER);
        shots.add(plus, BorderLayout.EAST);
        UI.addRow(left, shots, 0);

        // --- Şuruplar ---
        UI.addRow(right, UI.section("Şuruplar & Soslar"), 10);
        for (Syrup s : Syrup.values()) {
            JPanel row = UI.transparent(new BorderLayout(8, 2));
            row.add(UI.label(s.label() + "  (+" + Theme.moneyShort(s.pricePerPump()) + "/pompa)", 12.5f, Font.PLAIN, TEXT), BorderLayout.NORTH);
            JSlider slider = new JSlider(0, Syrup.MAX_PUMPS, builder.pumps(s));
            slider.setOpaque(false);
            slider.setSnapToTicks(true);
            slider.setMajorTickSpacing(1);
            JLabel count = UI.label(String.valueOf(builder.pumps(s)), 13, Font.BOLD, ACCENT);
            count.setHorizontalAlignment(SwingConstants.CENTER);
            count.setPreferredSize(new Dimension(18, 22));
            JButton sMinus = UI.small("−");
            JButton sPlus = UI.small("+");
            sMinus.addActionListener(e -> slider.setValue(Math.max(0, slider.getValue() - 1)));
            sPlus.addActionListener(e -> slider.setValue(Math.min(Syrup.MAX_PUMPS, slider.getValue() + 1)));
            slider.addChangeListener(e -> {
                int v = slider.getValue();
                count.setText(String.valueOf(v));
                builder.syrup(s, v);
                update();
            });
            JPanel stepper = UI.flow(FlowLayout.RIGHT, 3);
            stepper.add(sMinus);
            stepper.add(count);
            stepper.add(sPlus);
            row.add(slider, BorderLayout.CENTER);
            row.add(stepper, BorderLayout.EAST);
            UI.addRow(right, row, 10);
        }
        right.add(Box.createVerticalStrut(6));

        // --- Tatlılık ---
        UI.addRow(right, UI.section("Tatlılık Derecesi"), 8);
        JPanel sweet = UI.transparent(new GridLayout(1, 0, 8, 0));
        ButtonGroup swg = new ButtonGroup();
        for (Sweetness sw : Sweetness.values()) {
            JToggleButton t = UI.tile(sw.label());
            t.setSelected(builder.sweetness() == sw);
            t.addActionListener(e -> { builder.sweetness(sw); update(); });
            swg.add(t);
            sweet.add(t);
        }
        UI.addRow(right, sweet, 18);

        // --- Ekstralar ---
        UI.addRow(right, UI.section("Ekstralar"), 8);
        JPanel extras = UI.transparent(new GridLayout(0, 2, 8, 8));
        for (Extra ex : Extra.values()) {
            JToggleButton t = UI.tile(ex.label() + (ex.price() > 0 ? " (+" + Theme.moneyShort(ex.price()) + ")" : ""));
            t.setSelected(builder.hasExtra(ex));
            t.addActionListener(e -> { builder.extra(ex, t.isSelected()); update(); });
            extras.add(t);
        }
        UI.addRow(right, extras, 0);

        left.revalidate();
        right.revalidate();
        left.repaint();
        right.repaint();
        update();
    }

    private void update() {
        CoffeeConfig c = builder.build();
        Beverage b = BeverageFactory.create(c);

        previewName.setText(c.item().name());
        previewInfo.setText((c.item().isCold() ? "Soğuk Kahve" : "Sıcak Kahve") + "  •  " + c.size().volume());

        previewTags.removeAll();
        String shotUnit = c.item().isMatcha() ? " Ölçü Matcha" : " Shot Espresso";
        previewTags.add(new TagChip(c.shots() + shotUnit));
        for (String tag : b.tags()) {
            previewTags.add(new TagChip(tag));
        }
        previewTags.revalidate();
        previewTags.repaint();

        priceLabel.setText(Theme.money(b.price()));
        kcalLabel.setText("Besin Değeri: ~" + b.calories() + " kcal");
        String unit = c.item().isMatcha() ? " Ölçü" : " Shot";
        shotLabel.setText(c.shots() + unit + (c.shots() == c.item().defaultShots() ? " (Standart)" : ""));
        submit.setText(editing == null ? "Özelleştirilmiş Kahveyi Sepete Ekle" : "Değişiklikleri Kaydet");
    }

    private void submit() {
        CoffeeConfig c = builder.build();
        if (editing == null) {
            Cart.get().add(c, 1);
            nav.toast(c.item().name() + " sepete eklendi", String.join(", ", BeverageFactory.create(c).tags()));
            nav.go(MainFrame.Page.MENU);
        } else {
            Cart.get().replace(editing, c);
            nav.toast("Sepet güncellendi", c.item().name() + " düzenlendi.");
            nav.go(MainFrame.Page.CHECKOUT);
        }
    }
}
