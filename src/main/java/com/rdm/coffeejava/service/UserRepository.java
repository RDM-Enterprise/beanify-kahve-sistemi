package com.rdm.coffeejava.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.rdm.coffeejava.model.User;
import com.rdm.coffeejava.model.UserRole;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Kullanıcı verilerini {@code data/users.json} dosyasında JSON formatında okur ve yazar.
 */
public final class UserRepository {
    public static final Path DEFAULT_FILE = Path.of("data", "users.json");
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    /** JSON kök nesnesi. */
    private static final class Store {
        String lastRememberedEmail = "sabri@coffeejava.app";
        List<User> users = new ArrayList<>();
    }

    private final Path file;
    private Store store;

    public UserRepository() {
        this(DEFAULT_FILE);
    }

    public UserRepository(Path file) {
        this.file = Objects.requireNonNull(file);
        loadOrSeed();
    }

    public Path file() { return file; }

    public synchronized List<User> all() {
        return Collections.unmodifiableList(store.users);
    }

    public synchronized String lastRememberedEmail() {
        return store.lastRememberedEmail == null ? "" : store.lastRememberedEmail;
    }

    public synchronized void setLastRememberedEmail(String email) {
        store.lastRememberedEmail = email == null ? "" : email.trim();
        save();
    }

    public synchronized Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        String norm = normalizeEmail(email);
        return store.users.stream()
                .filter(u -> normalizeEmail(u.email()).equals(norm))
                .findFirst();
    }

    public synchronized User create(String name, String email, String phone, String rawPassword,
                                    UserRole role, String favoriteBranch) {
        UserRole effectiveRole = role == null ? UserRole.CUSTOMER : role;
        String prefix = effectiveRole == UserRole.BARISTA ? User.BARISTA_ID_PREFIX : "USR";
        String id = nextId(prefix);
        User user = new User(
                id,
                name.trim(),
                normalizeEmail(email),
                phone == null ? "" : phone.trim(),
                hashPassword(rawPassword),
                effectiveRole,
                User.WELCOME_POINTS,
                favoriteBranch == null || favoriteBranch.isBlank() ? AppSettings.BRANCHES.get(0) : favoriteBranch,
                "",
                LocalDateTime.now().format(TS_FMT)
        );
        store.users.add(user);
        save();
        return user;
    }

    public synchronized boolean deleteById(String userId) {
        if (userId == null || userId.isBlank()) return false;
        String target = userId.trim();
        User found = null;
        for (User u : store.users) {
            if (u.id() != null && u.id().trim().equalsIgnoreCase(target)) {
                found = u;
                break;
            }
        }
        if (found == null) return false;
        store.users.remove(found);
        if (store.lastRememberedEmail != null
                && normalizeEmail(store.lastRememberedEmail).equals(normalizeEmail(found.email()))) {
            store.lastRememberedEmail = "";
        }
        save();
        return true;
    }

    private String nextId(String prefix) {
        String head = prefix + "-";
        int max = 1000;
        for (User u : store.users) {
            if (u.id() != null && u.id().toUpperCase(Locale.ROOT).startsWith(head)) {
                try {
                    int n = Integer.parseInt(u.id().substring(head.length()).trim());
                    if (n > max) max = n;
                } catch (NumberFormatException ignored) {}
            }
        }
        return head + (max + 1);
    }

    public synchronized void save() {
        try {
            Path parent = file.getParent();
            if (parent != null) Files.createDirectories(parent);
            String json = GSON.toJson(store);
            Files.writeString(file, json + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Kullanıcı verisi kaydedilemedi: " + file, e);
        }
    }

    public static boolean verifyPassword(User user, String rawPassword) {
        if (user == null || rawPassword == null) return false;
        String stored = user.passwordHash();
        if (stored == null) return false;
        return stored.equals(hashPassword(rawPassword)) || stored.equals(rawPassword);
    }

    public static String hashPassword(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private void loadOrSeed() {
        if (Files.isRegularFile(file)) {
            try {
                String json = Files.readString(file, StandardCharsets.UTF_8);
                Store loaded = GSON.fromJson(json, Store.class);
                if (loaded != null && loaded.users != null) {
                    this.store = loaded;
                    return;
                }
            } catch (Exception ignored) {}
        }
        this.store = new Store();
        String now = LocalDateTime.now().format(TS_FMT);
        this.store.users.add(new User(
                "USR-1001", "Sabri Yılmaz", "sabri@coffeejava.app", "0555 123 45 67",
                hashPassword("123456"), UserRole.CUSTOMER, 750,
                AppSettings.BRANCHES.get(0), "brand/avatar.png", now));
        this.store.users.add(new User(
                "BSR-1001", "Basri Arın", "barista@coffeejava.app", "0553 791 57 00",
                hashPassword("123456"), UserRole.BARISTA, 320,
                AppSettings.BRANCHES.get(0), "", now));
        save();
    }
}
