package com.rdm.coffeejava.model;

import java.util.Locale;

/**
 * {@code data/users.json} dosyasında saklanan kullanıcı modeli.
 */
public final class User {
    public static final int REWARD_THRESHOLD = 1000;
    public static final int WELCOME_POINTS = 100;
    public static final String BARISTA_ID_PREFIX = "BSR";

    private String id;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;
    private UserRole role;
    private int points;
    private String favoriteBranch;
    private String avatar;
    private String createdAt;

    /** Gson serileştirme için parametresiz kurucu. */
    public User() {}

    public User(String id, String name, String email, String phone, String passwordHash,
                UserRole role, int points, String favoriteBranch, String avatar, String createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.role = role == null ? UserRole.CUSTOMER : role;
        this.points = points;
        this.favoriteBranch = favoriteBranch;
        this.avatar = avatar;
        this.createdAt = createdAt;
    }

    public String id() { return id; }
    public String name() { return name; }
    public String email() { return email; }
    public String phone() { return phone == null ? "" : phone; }
    public String passwordHash() { return passwordHash; }
    public UserRole role() { return role == null ? UserRole.CUSTOMER : role; }
    public int points() { return points; }
    public String favoriteBranch() { return favoriteBranch; }
    public String avatar() { return avatar; }
    public String createdAt() { return createdAt; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setFavoriteBranch(String favoriteBranch) { this.favoriteBranch = favoriteBranch; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public void addPoints(int p) { this.points += Math.max(0, p); }

    public boolean canRedeemFreeCoffee() {
        return points >= REWARD_THRESHOLD;
    }

    public int availableFreeCoffees() {
        return Math.max(0, points / REWARD_THRESHOLD);
    }

    public boolean spendPoints(int p) {
        if (p <= 0 || points < p) return false;
        this.points -= p;
        return true;
    }

    /** Kullanıcı kodu BSR ile başlıyorsa Barista Paneline erişebilir (USR kodlular erişemez). */
    public boolean canAccessBaristaPanel() {
        return id != null && id.trim().toUpperCase(Locale.ROOT).startsWith(BARISTA_ID_PREFIX);
    }

    /** Sadakat puanına göre üyelik seviyesi. */
    public String membershipTier() {
        if (canAccessBaristaPanel()) return "Coffee Java Barista Ekibi";
        if (points >= 1500) return "Coffee Java Platinum Üye";
        if (points >= 500) return "Coffee Java Gold Üye";
        return "Coffee Java Standart Üye";
    }

    public String initials() {
        if (name == null || name.isBlank()) return "U";
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty() && sb.length() < 2) sb.append(p.charAt(0));
        }
        return sb.toString().toUpperCase(Locale.of("tr"));
    }
}
