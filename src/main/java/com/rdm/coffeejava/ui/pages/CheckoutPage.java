package com.rdm.coffeejava.ui.pages;

import com.formdev.flatlaf.FlatClientProperties;
import com.rdm.coffeejava.model.CartItem;
import com.rdm.coffeejava.model.Order;
import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.payment.*;
import com.rdm.coffeejava.service.AuthService;
import com.rdm.coffeejava.service.Cart;
import com.rdm.coffeejava.service.Discount;
import com.rdm.coffeejava.service.DiscountService;
import com.rdm.coffeejava.service.OrderService;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.MainFrame;
import com.rdm.coffeejava.ui.Theme;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.UI.CoffeeImage;
import com.rdm.coffeejava.ui.UI.QtyStepper;
import com.rdm.coffeejava.ui.UI.RoundedPanel;
import com.rdm.coffeejava.ui.UI.TagChip;
import com.rdm.coffeejava.ui.UI.WrapFlow;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

import static com.rdm.coffeejava.ui.Theme.*;

/** Sepetim & Ödeme sayfası. */
public class CheckoutPage extends JPanel implements MainFrame.Refreshable {
    private final MainFrame nav;
    private final JPanel list = UI.vbox();
    private final JLabel subtotal = UI.label("", 13.5f, Font.PLAIN, TEXT);
    private final JLabel rewardDiscount = UI.label("", 13.5f, Font.BOLD, SUCCESS);
    private final JPanel rewardSummaryRow;
    private final JLabel discount = UI.label("", 13.5f, Font.PLAIN, DANGER);
    private final JLabel discountName = UI.label("İndirim:", 13.5f, Font.PLAIN, MUTED);
    private final JLabel total = UI.label("", 22, Font.BOLD, ACCENT);

    private final JToggleButton rewardBtn = UI.tile("1000 ★ ile 1 Kahve Ücretsiz Al");
    private final JLabel rewardStatus = UI.muted(" ");

    private final JTextField code = new JTextField();
    private final JLabel codeStatus = UI.muted(" ");
    private final JButton pay = UI.primary("");
    private final JToggleButton cardBtn = UI.tile("Kredi / Banka Kartı");
    private final JToggleButton cashBtn = UI.tile("Nakit (Kasada)");

    public CheckoutPage(MainFrame nav) {
        super(new BorderLayout(18, 0));
        this.nav = nav;
        this.rewardSummaryRow = UI.summaryRow(
                UI.label("Ücretsiz Kahve (1000 ★):", 13.5f, Font.PLAIN, SUCCESS), rewardDiscount);
        setBackground(BG);
        setBorder(UI.pad(18, 24, 20, 24));

        JPanel leftSide = UI.transparent(new BorderLayout(0, 14));
        JPanel head = UI.vbox();
        JButton back = UI.link("Alışverişe Devam Et", MUTED);
        back.setIcon(Icons.of(Icons.Type.BACK, 14, MUTED));
        back.addActionListener(e -> nav.go(MainFrame.Page.MENU));
        back.setAlignmentX(LEFT_ALIGNMENT);
        head.add(back);
        head.add(Box.createVerticalStrut(6));
        JLabel t = UI.title("Sepetim & Ödeme");
        t.setAlignmentX(LEFT_ALIGNMENT);
        head.add(t);
        leftSide.add(head, BorderLayout.NORTH);
        JPanel holder = UI.transparent(new BorderLayout());
        holder.add(list, BorderLayout.NORTH);
        leftSide.add(UI.scroll(holder), BorderLayout.CENTER);
        add(leftSide, BorderLayout.CENTER);

        add(summary(), BorderLayout.EAST);

        Cart.get().addListener(this::refresh);
        AuthService.get().addListener(this::refresh);
        refresh();
    }

    @Override
    public void onShow() {
        refresh();
    }

    private JComponent summary() {
        RoundedPanel p = new RoundedPanel(new BorderLayout(), SURFACE, 18);
        p.setBorderColor(BORDER);
        p.setBorder(UI.pad(18, 18, 18, 18));
        p.setPreferredSize(new Dimension(360, 0));
        JPanel box = UI.vbox();

        UI.addRow(box, UI.label("Sipariş Özeti", 17, Font.BOLD, TEXT), 14);
        UI.addRow(box, UI.summaryRow(UI.label("Ara Toplam:", 13.5f, Font.PLAIN, MUTED), subtotal), 8);
        UI.addRow(box, rewardSummaryRow, 8);
        UI.addRow(box, UI.summaryRow(discountName, discount), 12);
        UI.addRow(box, UI.separator(), 12);
        UI.addRow(box, UI.summaryRow(UI.label("Genel Toplam:", 16, Font.BOLD, TEXT), total), 16);

        // --- 1000 Puan Ücretsiz Kahve Ödülü ---
        UI.addRow(box, UI.section("Sadakat Ödülü (1000 ★)"), 6);
        rewardBtn.setIcon(Icons.of(Icons.Type.STAR, 16, MUTED));
        rewardBtn.setSelectedIcon(Icons.of(Icons.Type.STAR, 16, ACCENT));
        rewardBtn.setIconTextGap(10);
        rewardBtn.setHorizontalAlignment(SwingConstants.LEFT);
        rewardBtn.addActionListener(e -> Cart.get().setUseFreeCoffeeReward(rewardBtn.isSelected()));
        UI.addRow(box, rewardBtn, 4);
        UI.addRow(box, rewardStatus, 14);

        // --- İndirim Kodu ---
        code.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "İndirim Kodu Gir");
        code.putClientProperty(FlatClientProperties.STYLE, "margin:6,10,6,10");
        code.setToolTipText("Deneyin: " + String.join(", ", DiscountService.codes()));
        JButton apply = UI.secondary("Uygula");
        apply.addActionListener(e -> applyCode());
        code.addActionListener(e -> applyCode());
        JPanel codeRow = UI.transparent(new BorderLayout(8, 0));
        codeRow.add(code, BorderLayout.CENTER);
        codeRow.add(apply, BorderLayout.EAST);
        UI.addRow(box, codeRow, 4);
        UI.addRow(box, codeStatus, 14);

        // --- Ödeme Yöntemi (Yalnızca Kredi/Banka Kartı ve Nakit) ---
        UI.addRow(box, UI.section("Ödeme Yöntemi"), 8);
        ButtonGroup g = new ButtonGroup();
        JPanel methods = UI.transparent(new GridLayout(0, 1, 0, 8));
        setup(cardBtn, Icons.Type.CARD, g, methods);
        setup(cashBtn, Icons.Type.CASH, g, methods);
        cardBtn.setSelected(true);
        UI.addRow(box, methods, 18);

        pay.setIcon(Icons.of(Icons.Type.ARROW, 15, BG));
        pay.setHorizontalTextPosition(SwingConstants.LEFT);
        pay.addActionListener(e -> pay());
        UI.addRow(box, pay, 0);

        p.add(box, BorderLayout.NORTH);
        return p;
    }

    private void setup(JToggleButton b, Icons.Type icon, ButtonGroup g, JPanel parent) {
        b.setIcon(Icons.of(icon, 17, MUTED));
        b.setSelectedIcon(Icons.of(icon, 17, ACCENT));
        b.setIconTextGap(10);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        g.add(b);
        parent.add(b);
    }

    private void applyCode() {
        String c = code.getText();
        if (c.isBlank()) {
            Cart.get().applyDiscount(Discount.NONE);
            codeStatus.setText(" ");
            return;
        }
        Optional<Discount> d = DiscountService.find(c);
        if (d.isPresent()) {
            Cart.get().applyDiscount(d.get());
            codeStatus.setForeground(SUCCESS);
            codeStatus.setText("✓ " + d.get().code() + " uygulandı: " + d.get().description());
        } else {
            codeStatus.setForeground(DANGER);
            codeStatus.setText("Geçersiz indirim kodu.");
        }
    }

    private void refresh() {
        Cart cart = Cart.get();
        User u = AuthService.get().currentUser();
        int pts = u != null ? u.points() : 0;
        boolean hasRewardRight = u != null && u.canRedeemFreeCoffee();

        if ((!hasRewardRight || cart.isEmpty()) && cart.useFreeCoffeeReward()) {
            cart.setUseFreeCoffeeReward(false);
            return;
        }

        list.removeAll();
        if (cart.isEmpty()) {
            RoundedPanel empty = new RoundedPanel(new BorderLayout(), SURFACE, 18);
            empty.setBorder(UI.pad(40, 20, 40, 20));
            JLabel l = UI.label("Sepetiniz boş. Menüden kahvenizi seçip özelleştirebilirsiniz.", 14, Font.PLAIN, MUTED);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            empty.add(l);
            UI.addRow(list, empty, 0);
        }
        for (CartItem item : cart.items()) UI.addRow(list, row(item), 12);

        boolean usingReward = cart.useFreeCoffeeReward();
        rewardBtn.setEnabled(hasRewardRight && !cart.isEmpty());
        rewardBtn.setSelected(usingReward);
        if (hasRewardRight) {
            rewardBtn.setText(usingReward
                    ? "Ücretsiz Kahve Uygulandı (-1000 ★)"
                    : "1000 ★ ile 1 Kahve Ücretsiz Al");
            rewardStatus.setForeground(usingReward ? SUCCESS : ACCENT);
            rewardStatus.setText(usingReward
                    ? "Sipariş onaylandığında 1000 ★ düşülecek (Kalan: " + (pts - User.REWARD_THRESHOLD) + " ★)"
                    : "Puanınız: " + pts + " ★ (" + u.availableFreeCoffees() + " adet ücretsiz kahve hakkı)");
        } else {
            rewardBtn.setText("1000 ★ ile 1 Kahve Ücretsiz Al");
            rewardStatus.setForeground(MUTED);
            rewardStatus.setText("Puanınız: " + pts + " / " + User.REWARD_THRESHOLD + " ★ ("
                    + Math.max(0, User.REWARD_THRESHOLD - pts) + " ★ kaldı)");
        }

        rewardSummaryRow.setVisible(usingReward);
        rewardDiscount.setText("-" + Theme.money(cart.freeCoffeeDiscountAmount()));

        subtotal.setText(Theme.money(cart.subtotal()));
        discountName.setText(cart.discount() == Discount.NONE ? "İndirim:" : "İndirim (" + cart.discount().code() + "):");
        discount.setText("-" + Theme.money(cart.discountAmount()));
        total.setText(Theme.money(cart.total()));

        boolean freeOrder = !cart.isEmpty() && usingReward && cart.total() <= 0.001;
        cardBtn.setEnabled(!freeOrder);
        cashBtn.setEnabled(!freeOrder);
        pay.setText(freeOrder
                ? "Ücretsiz Kahveyi Al (-1000 ★)"
                : "Siparişi Tamamla & Öde (" + Theme.money(cart.total()) + ")");
        pay.setEnabled(!cart.isEmpty());

        if (cart.discount() == Discount.NONE && !code.getText().isBlank() && codeStatus.getForeground() == SUCCESS) {
            code.setText("");
            codeStatus.setText(" ");
        }
        list.revalidate();
        list.repaint();
    }

    private JComponent row(CartItem item) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(14, 0), SURFACE, 18);
        p.setBorderColor(BORDER);
        p.setBorder(UI.pad(10, 10, 10, 14));
        p.add(new CoffeeImage(item.config().item(), 92, 92, 12), BorderLayout.WEST);

        JPanel mid = UI.vbox();
        JLabel name = UI.label(item.config().item().name(), 15, Font.BOLD, TEXT);
        name.setAlignmentX(LEFT_ALIGNMENT);
        mid.add(name);
        mid.add(Box.createVerticalStrut(6));
        JPanel tags = UI.transparent(new WrapFlow(6));
        for (String tag : item.beverage().tags()) tags.add(new TagChip(tag));
        tags.setAlignmentX(LEFT_ALIGNMENT);
        mid.add(tags);
        mid.add(Box.createVerticalStrut(8));
        QtyStepper qty = new QtyStepper(item.quantity(), q -> Cart.get().setQuantity(item, q));
        qty.setAlignmentX(LEFT_ALIGNMENT);
        mid.add(qty);
        p.add(mid, BorderLayout.CENTER);

        JPanel right = UI.vbox();
        JLabel price = UI.label(Theme.money(item.lineTotal()), 15, Font.BOLD, TEXT);
        JLabel unit = UI.muted(item.quantity() + " x " + Theme.money(item.unitPrice()));
        price.setAlignmentX(RIGHT_ALIGNMENT);
        unit.setAlignmentX(RIGHT_ALIGNMENT);
        right.add(price);
        right.add(unit);
        right.add(Box.createVerticalGlue());
        JPanel actions = UI.flow(FlowLayout.RIGHT, 6);
        JButton edit = UI.secondary("Düzenle");
        edit.setIcon(Icons.of(Icons.Type.EDIT, 13, TEXT));
        edit.addActionListener(e -> nav.edit(item));
        JButton del = UI.danger("Sil");
        del.setIcon(Icons.of(Icons.Type.TRASH, 13, DANGER));
        del.addActionListener(e -> Cart.get().remove(item));
        actions.add(edit);
        actions.add(del);
        actions.setAlignmentX(RIGHT_ALIGNMENT);
        actions.setMaximumSize(actions.getPreferredSize());
        right.add(actions);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private Optional<PaymentMethod> selectedMethod() {
        if (cashBtn.isSelected()) return Optional.of(new CashPayment());
        return askCardDialog().map(CardPayment::new);
    }

    private Optional<String> askCardDialog() {
        var u = AuthService.get().currentUser();
        JTextField name = new JTextField(u != null ? u.name() : "Ad Soyad", 20);
        JTextField number = new JTextField("4242 4242 4242 4242", 20);
        JTextField exp = new JTextField("12/28", 6);
        JPasswordField cvc = new JPasswordField("123", 4);

        JPanel p = new JPanel(new GridLayout(0, 1, 0, 4));
        p.add(UI.muted("Kart Üzerindeki İsim"));
        p.add(name);
        p.add(UI.muted("Kart Numarası"));
        p.add(number);
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        JPanel e = new JPanel(new BorderLayout());
        e.add(UI.muted("Son Kullanma"), BorderLayout.NORTH);
        e.add(exp);
        JPanel c = new JPanel(new BorderLayout());
        c.add(UI.muted("CVC"), BorderLayout.NORTH);
        c.add(cvc);
        row.add(e);
        row.add(c);
        p.add(row);

        while (true) {
            int r = JOptionPane.showConfirmDialog(this, p, "Kart ile Ödeme", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return Optional.empty();
            String err = null;
            if (name.getText().isBlank()) err = "İsim boş olamaz.";
            else if (!CardPayment.isValid(number.getText())) err = "Kart numarası geçersiz (Luhn kontrolü).";
            else if (!exp.getText().matches("(0[1-9]|1[0-2])/\\d{2}")) err = "Son kullanma tarihi AA/YY formatında olmalı.";
            else if (!new String(cvc.getPassword()).matches("\\d{3,4}")) err = "CVC 3 veya 4 haneli olmalı.";
            if (err == null) return Optional.of(number.getText());
            JOptionPane.showMessageDialog(this, err, "Hatalı Bilgi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void pay() {
        Cart cart = Cart.get();
        if (cart.isEmpty()) return;

        boolean redeemReward = cart.useFreeCoffeeReward();
        User current = AuthService.get().currentUser();
        if (redeemReward && (current == null || !current.canRedeemFreeCoffee())) {
            JOptionPane.showMessageDialog(this,
                    "Ücretsiz kahve ödülü için en az " + User.REWARD_THRESHOLD + " ★ puan gereklidir.",
                    "Yetersiz Puan", JOptionPane.WARNING_MESSAGE);
            cart.setUseFreeCoffeeReward(false);
            return;
        }

        double amount = cart.total();
        String paymentName;
        String paymentMessage;
        int earned = 0;

        if (redeemReward && amount <= 0.001) {
            paymentName = "Ücretsiz Kahve (1000 ★)";
            paymentMessage = "1000 ★ sadakat puanınız kullanılarak kahveniz ücretsiz alındı.";
            amount = 0.0;
        } else {
            Optional<PaymentMethod> method = selectedMethod();
            if (method.isEmpty()) return;
            PaymentMethod pm = method.get();
            PaymentResult result = pm.pay(amount);
            if (!result.success()) {
                JOptionPane.showMessageDialog(this, result.message(), "Ödeme Başarısız", JOptionPane.ERROR_MESSAGE);
                return;
            }
            paymentName = redeemReward ? pm.name() + " + 1000 ★ Ödül" : pm.name();
            paymentMessage = result.message();
            earned = (int) (amount / 10) * pm.pointMultiplier();
        }

        if (redeemReward) {
            AuthService.get().spendPointsFromCurrentUser(User.REWARD_THRESHOLD);
        }
        if (earned > 0) {
            AuthService.get().addPointsToCurrentUser(earned);
        }

        Order order = OrderService.get().place(cart.items(), amount, paymentName);
        cart.clear();

        User updated = AuthService.get().currentUser();
        int remainingPts = updated != null ? updated.points() : 0;
        String pointsHtml = (redeemReward ? "<br>Kullanılan ödül puanı: <b>-" + User.REWARD_THRESHOLD + " ★</b>" : "")
                + "<br>Kazanılan puan: <b>+" + earned + " ★</b>"
                + "<br>Güncel puan bakiyesi: <b>" + remainingPts + " ★</b>";

        JOptionPane.showMessageDialog(this,
                "<html><b>Sipariş #" + order.number() + " alındı!</b><br><br>" + paymentMessage + pointsHtml + "</html>",
                "Sipariş Onaylandı", JOptionPane.INFORMATION_MESSAGE);
        nav.go(MainFrame.Page.TRACKING);
    }
}
