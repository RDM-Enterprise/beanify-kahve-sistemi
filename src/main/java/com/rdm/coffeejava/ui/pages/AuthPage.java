package com.rdm.coffeejava.ui.pages;

import com.formdev.flatlaf.FlatClientProperties;
import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.service.AppSettings;
import com.rdm.coffeejava.service.AuthResult;
import com.rdm.coffeejava.service.AuthService;
import com.rdm.coffeejava.service.MenuRepository;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.UI;
import com.rdm.coffeejava.ui.components.CoffeeImage;
import com.rdm.coffeejava.ui.components.LogoView;
import com.rdm.coffeejava.ui.components.RoundedPanel;

import javax.swing.*;
import java.awt.*;
import java.util.function.BiConsumer;

import static com.rdm.coffeejava.ui.Theme.*;

/**
 * Kullanıcı Girişi ve Yeni Kullanıcı Kaydı ekranı.
 * Kayıt olan veya giriş yapan kullanıcılar {@code data/users.json} üzerinden doğrulanır ve saklanır.
 */
public class AuthPage extends JPanel {
    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_REGISTER = "REGISTER";

    private final BiConsumer<User, String> onAuthenticated;
    private final CardLayout formCards = new CardLayout();
    private final JPanel formContainer = UI.transparent(formCards);
    private final JToggleButton loginTab = UI.tile("Giriş Yap");
    private final JToggleButton registerTab = UI.tile("Yeni Kullanıcı Kaydı");

    // Giriş alanları
    private final JTextField loginEmail = new JTextField();
    private final JPasswordField loginPassword = new JPasswordField();
    private final JCheckBox rememberMe = new JCheckBox("Beni hatırla", true);
    private final JLabel loginMessage = UI.label(" ", 12.5f, Font.PLAIN, DANGER);

    // Kayıt alanları
    private final JTextField regName = new JTextField();
    private final JTextField regEmail = new JTextField();
    private final JTextField regPhone = new JTextField();
    private final JComboBox<String> regBranch = new JComboBox<>(AppSettings.BRANCHES.toArray(String[]::new));
    private final JPasswordField regPassword = new JPasswordField();
    private final JPasswordField regConfirm = new JPasswordField();
    private final JLabel regMessage = UI.label(" ", 12.5f, Font.PLAIN, DANGER);

    public AuthPage(BiConsumer<User, String> onAuthenticated) {
        super(new GridBagLayout());
        this.onAuthenticated = onAuthenticated;
        setBackground(BG);

        RoundedPanel shell = new RoundedPanel(new GridBagLayout(), SURFACE, 24);
        shell.setBorderColor(BORDER);
        shell.setPreferredSize(new Dimension(950, 620));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1.0;

        gc.gridx = 0;
        gc.weightx = 0.43;
        shell.add(buildShowcase(), gc);

        gc.gridx = 1;
        gc.weightx = 0.57;
        shell.add(buildFormSide(), gc);

        add(shell);
        prepareForShow();
    }

    /** Çıkış yapıldığında veya ekran ilk açıldığında alanları hazırlar. */
    public void prepareForShow() {
        String remembered = AuthService.get().repository().lastRememberedEmail();
        loginEmail.setText(remembered);
        rememberMe.setSelected(!remembered.isBlank());
        loginPassword.setText("");
        loginMessage.setText(" ");
        regMessage.setText(" ");
        showTab(CARD_LOGIN);
    }

    /** Test veya dış çağrılar için sekme değiştirir. */
    public void showRegisterTab() {
        showTab(CARD_REGISTER);
    }

    private void showTab(String card) {
        boolean isLogin = CARD_LOGIN.equals(card);
        loginTab.setSelected(isLogin);
        registerTab.setSelected(!isLogin);
        loginMessage.setText(" ");
        regMessage.setText(" ");
        formCards.show(formContainer, card);
    }

    private JComponent buildShowcase() {
        RoundedPanel p = new RoundedPanel(new BorderLayout(0, 16), SURFACE_2, 24);
        p.setBorder(UI.pad(28, 28, 26, 28));

        JPanel brand = UI.flow(FlowLayout.LEFT, 12);
        brand.add(new LogoView(54));
        JPanel titles = UI.vbox();
        titles.add(UI.label("Coffee Java", 26, Font.BOLD, TEXT));
        titles.add(UI.label("Good Coffee, Good Mood.", 12, Font.ITALIC, MUTED));
        brand.add(titles);
        p.add(brand, BorderLayout.NORTH);

        CoffeeImage hero = new CoffeeImage(MenuRepository.byId("coffee_java_special"), 350, 250, 18);
        p.add(hero, BorderLayout.CENTER);

        JPanel features = UI.vbox();
        UI.addRow(features, featureRow(Icons.Type.CUP, "Kahveni damak tadına göre katman katman tasarla"), 10);
        UI.addRow(features, featureRow(Icons.Type.STAR, "Her siparişte Coffee Java Yıldız Puan kazan"), 10);
        UI.addRow(features, featureRow(Icons.Type.USER, "Hesap ve puanların data/users.json içinde saklanır"), 0);
        p.add(features, BorderLayout.SOUTH);
        return p;
    }

    private static JComponent featureRow(Icons.Type icon, String text) {
        JLabel l = UI.label(text, 12.5f, Font.PLAIN, TEXT);
        l.setIcon(Icons.of(icon, 16, ACCENT));
        l.setIconTextGap(10);
        return l;
    }

    private JComponent buildFormSide() {
        JPanel side = UI.transparent(new BorderLayout(0, 16));
        side.setBorder(UI.pad(26, 32, 24, 32));

        ButtonGroup tabs = new ButtonGroup();
        tabs.add(loginTab);
        tabs.add(registerTab);
        loginTab.setSelected(true);
        loginTab.addActionListener(e -> showTab(CARD_LOGIN));
        registerTab.addActionListener(e -> showTab(CARD_REGISTER));

        JPanel tabBar = UI.transparent(new GridLayout(1, 2, 10, 0));
        tabBar.add(loginTab);
        tabBar.add(registerTab);
        side.add(tabBar, BorderLayout.NORTH);

        formContainer.add(buildLoginForm(), CARD_LOGIN);
        formContainer.add(buildRegisterForm(), CARD_REGISTER);
        side.add(formContainer, BorderLayout.CENTER);
        return side;
    }

    private JComponent buildLoginForm() {
        JPanel box = UI.vbox();
        box.add(Box.createVerticalStrut(6));
        UI.addRow(box, UI.label("Tekrar Hoş Geldiniz", 21, Font.BOLD, TEXT), 4);
        UI.addRow(box, UI.muted("Sipariş vermek ve puanlarınızı kullanmak için giriş yapın."), 18);

        styleTextField(loginEmail, "ornek@eposta.com", Icons.Type.MAIL);
        stylePasswordField(loginPassword, "Şifrenizi girin");
        loginEmail.addActionListener(e -> loginPassword.requestFocusInWindow());
        loginPassword.addActionListener(e -> doLogin());

        UI.addRow(box, fieldBlock("E-posta Adresi", loginEmail), 12);
        UI.addRow(box, fieldBlock("Şifre", loginPassword), 8);

        rememberMe.setOpaque(false);
        rememberMe.setForeground(MUTED);
        UI.addRow(box, rememberMe, 8);
        UI.addRow(box, loginMessage, 10);

        JButton loginBtn = UI.primary("Giriş Yap");
        loginBtn.setIcon(Icons.of(Icons.Type.ARROW, 15, BG));
        loginBtn.setHorizontalTextPosition(SwingConstants.LEFT);
        loginBtn.addActionListener(e -> doLogin());
        UI.addRow(box, loginBtn, 18);

        UI.addRow(box, UI.separator(), 12);
        UI.addRow(box, UI.muted("Hızlı Demo Girişi (Şifre: 123456)"), 8);

        JPanel demos = UI.transparent(new GridLayout(1, 2, 10, 0));
        JButton demoCustomer = UI.secondary("Sabri Yılmaz (Müşteri)");
        demoCustomer.setIcon(Icons.of(Icons.Type.USER, 14, ACCENT));
        demoCustomer.addActionListener(e -> quickDemo("sabri@coffeejava.app", "123456"));

        JButton demoBarista = UI.secondary("Basri Arın (Barista)");
        demoBarista.setIcon(Icons.of(Icons.Type.BARISTA, 14, ACCENT));
        demoBarista.addActionListener(e -> quickDemo("barista@coffeejava.app", "123456"));

        demos.add(demoCustomer);
        demos.add(demoBarista);
        UI.addRow(box, demos, 14);

        JButton goReg = UI.link("Hesabınız yok mu? Yeni Kullanıcı Kaydı Oluşturun →", ACCENT);
        goReg.addActionListener(e -> showTab(CARD_REGISTER));
        UI.addRow(box, goReg, 0);
        return wrapTop(box);
    }

    private JComponent buildRegisterForm() {
        JPanel box = UI.vbox();
        UI.addRow(box, UI.label("Yeni Hesap Oluştur", 20, Font.BOLD, TEXT), 4);
        UI.addRow(box, UI.muted("Üye olun, ilk kayda özel +" + User.WELCOME_POINTS + " ★ hoş geldin puanı kazanın."), 14);

        styleTextField(regName, "Adınız Soyadınız", Icons.Type.USER);
        styleTextField(regEmail, "ad@eposta.com", Icons.Type.MAIL);
        styleTextField(regPhone, "05XX XXX XX XX", Icons.Type.PHONE);
        stylePasswordField(regPassword, "En az 6 karakter");
        stylePasswordField(regConfirm, "Şifreyi tekrar girin");
        regConfirm.addActionListener(e -> doRegister());

        UI.addRow(box, fieldBlock("Ad Soyad", regName), 10);

        JPanel contactRow = UI.transparent(new GridLayout(1, 2, 10, 0));
        contactRow.add(fieldBlock("E-posta Adresi", regEmail));
        contactRow.add(fieldBlock("Telefon Numarası", regPhone));
        UI.addRow(box, contactRow, 10);

        regBranch.putClientProperty(FlatClientProperties.STYLE, "padding:6,10,6,10");
        UI.addRow(box, fieldBlock("Favori Şube", regBranch), 10);

        JPanel passRow = UI.transparent(new GridLayout(1, 2, 10, 0));
        passRow.add(fieldBlock("Şifre", regPassword));
        passRow.add(fieldBlock("Şifre Tekrar", regConfirm));
        UI.addRow(box, passRow, 8);

        UI.addRow(box, regMessage, 8);

        JButton regBtn = UI.primary("Kayıt Ol ve Giriş Yap");
        regBtn.setIcon(Icons.of(Icons.Type.ARROW, 15, BG));
        regBtn.setHorizontalTextPosition(SwingConstants.LEFT);
        regBtn.addActionListener(e -> doRegister());
        UI.addRow(box, regBtn, 10);

        JButton goLogin = UI.link("Zaten hesabınız var mı? Giriş Yapın", ACCENT);
        goLogin.addActionListener(e -> showTab(CARD_LOGIN));
        UI.addRow(box, goLogin, 0);
        return wrapTop(box);
    }

    private static JComponent wrapTop(JComponent c) {
        JPanel p = UI.transparent(new BorderLayout());
        p.add(c, BorderLayout.NORTH);
        return p;
    }

    private static JPanel fieldBlock(String labelText, JComponent input) {
        JPanel p = UI.transparent(new BorderLayout(0, 4));
        p.add(UI.label(labelText, 12, Font.BOLD, MUTED), BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    private static void styleTextField(JTextField field, String placeholder, Icons.Type icon) {
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of(icon, 15, MUTED));
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        field.putClientProperty(FlatClientProperties.STYLE, "margin:6,10,6,10");
    }

    private static void stylePasswordField(JPasswordField field, String placeholder) {
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of(Icons.Type.LOCK, 15, MUTED));
        field.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true; margin:6,10,6,10");
    }

    private void quickDemo(String email, String password) {
        loginEmail.setText(email);
        loginPassword.setText(password);
        doLogin();
    }

    private void doLogin() {
        AuthResult res = AuthService.get().login(
                loginEmail.getText(),
                new String(loginPassword.getPassword()),
                rememberMe.isSelected());
        if (!res.success()) {
            loginMessage.setForeground(DANGER);
            loginMessage.setText(res.message());
            return;
        }
        loginPassword.setText("");
        loginMessage.setText(" ");
        onAuthenticated.accept(res.user(), res.message());
    }

    private void doRegister() {
        AuthResult res = AuthService.get().register(
                regName.getText(),
                regEmail.getText(),
                regPhone.getText(),
                new String(regPassword.getPassword()),
                new String(regConfirm.getPassword()),
                (String) regBranch.getSelectedItem());
        if (!res.success()) {
            regMessage.setForeground(DANGER);
            regMessage.setText(res.message());
            return;
        }
        regName.setText("");
        regEmail.setText("");
        regPhone.setText("");
        regPassword.setText("");
        regConfirm.setText("");
        regMessage.setText(" ");
        onAuthenticated.accept(res.user(), res.message());
    }
}
