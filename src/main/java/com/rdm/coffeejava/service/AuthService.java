package com.rdm.coffeejava.service;

import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.model.UserRole;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Oturum açma, yeni kullanıcı kaydı ve profil güncelleme işlemlerini yönetir.
 * <b>Singleton</b> + <b>Observer</b>: oturum veya kullanıcı puanı/bilgisi değiştiğinde
 * dinleyen tüm bileşenler güncellenir ve veriler {@code data/users.json} dosyasına yazılır.
 */
public final class AuthService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$");
    private static final AuthService INSTANCE = new AuthService(new UserRepository());

    private final UserRepository repository;
    private final List<Runnable> listeners = new ArrayList<>();
    private User currentUser;

    public AuthService(UserRepository repository) {
        this.repository = repository;
    }

    public static AuthService get() { return INSTANCE; }

    public UserRepository repository() { return repository; }

    public void addListener(Runnable l) { listeners.add(l); }

    private void fire() { new ArrayList<>(listeners).forEach(Runnable::run); }

    public boolean isLoggedIn() { return currentUser != null; }

    public User currentUser() { return currentUser; }

    public AuthResult login(String email, String password, boolean rememberMe) {
        if (email == null || email.isBlank()) return AuthResult.fail("Lütfen e-posta adresinizi girin.");
        if (password == null || password.isEmpty()) return AuthResult.fail("Lütfen şifrenizi girin.");

        Optional<User> opt = repository.findByEmail(email);
        if (opt.isEmpty() || !UserRepository.verifyPassword(opt.get(), password)) {
            return AuthResult.fail("E-posta adresi veya şifre hatalı.");
        }
        User user = opt.get();
        // Düz metin parola girilmişse güvenli özet (SHA-256) olarak güncelle
        String hashed = UserRepository.hashPassword(password);
        if (!hashed.equals(user.passwordHash())) {
            user.setPasswordHash(hashed);
            repository.save();
        }
        repository.setLastRememberedEmail(rememberMe ? user.email() : "");
        this.currentUser = user;
        if (user.favoriteBranch() != null && AppSettings.BRANCHES.contains(user.favoriteBranch())) {
            AppSettings.get().setBranch(user.favoriteBranch());
        }
        fire();
        return AuthResult.ok("Hoş geldiniz, " + user.name() + "!", user);
    }

    public AuthResult register(String name, String email, String phone, String password,
                               String confirmPassword, String favoriteBranch) {
        if (name == null || name.trim().length() < 2) {
            return AuthResult.fail("Ad Soyad en az 2 karakter olmalıdır.");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return AuthResult.fail("Lütfen geçerli bir e-posta adresi girin (örn. ad@eposta.com).");
        }
        if (repository.findByEmail(email).isPresent()) {
            return AuthResult.fail("Bu e-posta adresi ile kayıtlı bir kullanıcı zaten mevcut.");
        }
        if (password == null || password.length() < 6) {
            return AuthResult.fail("Şifre en az 6 karakter olmalıdır.");
        }
        if (!password.equals(confirmPassword)) {
            return AuthResult.fail("Girilen şifreler birbiriyle eşleşmiyor.");
        }

        User created = repository.create(name, email, phone, password, UserRole.CUSTOMER, favoriteBranch);
        repository.setLastRememberedEmail(created.email());
        this.currentUser = created;
        if (created.favoriteBranch() != null && AppSettings.BRANCHES.contains(created.favoriteBranch())) {
            AppSettings.get().setBranch(created.favoriteBranch());
        }
        fire();
        return AuthResult.ok("Kayıt başarılı! +" + User.WELCOME_POINTS + " ★ hoş geldin puanı kazandınız.", created);
    }

    public void addPointsToCurrentUser(int points) {
        if (currentUser == null || points <= 0) return;
        currentUser.addPoints(points);
        repository.save();
        fire();
    }

    public boolean spendPointsFromCurrentUser(int points) {
        if (currentUser == null || !currentUser.spendPoints(points)) return false;
        repository.save();
        fire();
        return true;
    }

    public AuthResult deleteCurrentAccount() {
        if (currentUser == null) return AuthResult.fail("Aktif oturum yok.");
        User deleted = currentUser;
        if (!repository.deleteById(deleted.id())) {
            return AuthResult.fail("Silinecek kullanıcı kaydı bulunamadı.");
        }
        this.currentUser = null;
        Cart.get().clear();
        fire();
        return AuthResult.ok("Hesabınız kalıcı olarak silindi.", deleted);
    }

    public AuthResult updateProfile(String name, String phone, String favoriteBranch, String newPassword) {
        if (currentUser == null) return AuthResult.fail("Aktif oturum yok.");
        if (name == null || name.trim().length() < 2) {
            return AuthResult.fail("Ad Soyad en az 2 karakter olmalıdır.");
        }
        if (newPassword != null && !newPassword.isBlank() && newPassword.length() < 6) {
            return AuthResult.fail("Yeni şifre en az 6 karakter olmalıdır.");
        }
        currentUser.setName(name.trim());
        currentUser.setPhone(phone == null ? "" : phone.trim());
        if (favoriteBranch != null && !favoriteBranch.isBlank()) {
            currentUser.setFavoriteBranch(favoriteBranch);
            AppSettings.get().setBranch(favoriteBranch);
        }
        if (newPassword != null && !newPassword.isBlank()) {
            currentUser.setPasswordHash(UserRepository.hashPassword(newPassword));
        }
        repository.save();
        fire();
        return AuthResult.ok("Profil bilgileriniz data/users.json dosyasına kaydedildi.", currentUser);
    }

    public void logout() {
        this.currentUser = null;
        Cart.get().clear();
        fire();
    }
}
