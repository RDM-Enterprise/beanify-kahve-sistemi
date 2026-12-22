package com.rdm.coffeejava.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.rdm.coffeejava.model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Kullanıcıya özel sipariş geçmişini {@code data/orders.json} dosyasında okur ve yazar.
 * Her kullanıcının sipariş listesi kendi kullanıcı kodu ({@code USR-1001}, {@code BSR-1001} vb.)
 * altında saklanır; uygulama kapatılıp açılsa bile sipariş geçmişi ve durumları korunur.
 */
public final class OrderRepository {
    public static final Path DEFAULT_FILE = Path.of("data", "orders.json");
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static final class Store {
        int nextOrderNumber = 1045;
        Map<String, List<OrderRecord>> ordersByUser = new LinkedHashMap<>();
    }

    private static final class OrderRecord {
        int number;
        String userId;
        String customerName;
        String customerEmail;
        String branch;
        String paymentName;
        double total;
        String status;
        String createdAt;
        List<ItemRecord> items = new ArrayList<>();
    }

    private static final class ItemRecord {
        String itemId;
        String itemName;
        int quantity;
        String size;
        String milk;
        int shots;
        Map<String, Integer> syrups = new LinkedHashMap<>();
        String sweetness;
        List<String> extras = new ArrayList<>();
    }

    private final Path file;
    private Store store;
    private long lastKnownMtime = -1L;

    public OrderRepository() {
        this(DEFAULT_FILE);
    }

    public OrderRepository(Path file) {
        this.file = Objects.requireNonNull(file);
        loadOrSeed();
    }

    public Path file() { return file; }

    /** Dosyadaki tüm kullanıcıların siparişlerini sipariş numarasına göre sıralı döndürür. */
    public synchronized List<Order> loadAllOrders() {
        List<Order> result = new ArrayList<>();
        for (Map.Entry<String, List<OrderRecord>> entry : store.ordersByUser.entrySet()) {
            String bucketUserId = entry.getKey();
            List<OrderRecord> records = entry.getValue();
            if (records == null) continue;
            for (OrderRecord rec : records) {
                Order parsed = fromRecord(bucketUserId, rec);
                if (parsed != null) result.add(parsed);
            }
        }
        result.sort(Comparator.comparingInt(Order::number));
        return result;
    }

    public synchronized int allocateNextOrderNumber() {
        syncNextOrderNumber();
        int assigned = store.nextOrderNumber++;
        return assigned;
    }

    /** Kullanıcının {@code ordersByUser} altında kendine ait bir sipariş listesi kaydı bulunmasını sağlar. */
    public synchronized void ensureUser(String userId) {
        String key = normalizeUserId(userId);
        if (key.isEmpty()) return;
        if (!store.ordersByUser.containsKey(key)) {
            store.ordersByUser.put(key, new ArrayList<>());
            save();
        }
    }

    /** Hesabı silinen kullanıcının sipariş geçmişini JSON dosyasından kaldırır. */
    public synchronized void deleteUserOrders(String userId) {
        String key = normalizeUserId(userId);
        if (key.isEmpty()) return;
        if (store.ordersByUser.remove(key) != null) {
            save();
        }
    }

    /** Siparişi ilgili kullanıcının geçmişine ekler veya mevcut siparişin durumunu günceller. */
    public synchronized void saveOrder(Order order) {
        if (order == null || !order.isCustomerOrder()) return;
        String key = normalizeUserId(order.userId());
        if (key.isEmpty()) return;

        List<OrderRecord> userOrders = store.ordersByUser.computeIfAbsent(key, k -> new ArrayList<>());
        OrderRecord updated = toRecord(order);

        int existingIdx = -1;
        for (int i = 0; i < userOrders.size(); i++) {
            if (userOrders.get(i).number == order.number()) {
                existingIdx = i;
                break;
            }
        }
        if (existingIdx >= 0) {
            userOrders.set(existingIdx, updated);
        } else {
            userOrders.add(updated);
        }

        if (order.number() >= store.nextOrderNumber) {
            store.nextOrderNumber = order.number() + 1;
        }
        save();
    }

    public synchronized void save() {
        try {
            Path parent = file.getParent();
            if (parent != null) Files.createDirectories(parent);
            String json = GSON.toJson(store);
            Files.writeString(file, json + System.lineSeparator(), StandardCharsets.UTF_8);
            lastKnownMtime = readMtime();
        } catch (IOException e) {
            throw new IllegalStateException("Sipariş geçmişi kaydedilemedi: " + file, e);
        }
    }

    /** Disk üzerindeki {@code orders.json} başka bir süreç/pencere tarafından güncellendiyse yeniden okur. */
    public synchronized boolean reloadIfModifiedOnDisk() {
        if (!Files.isRegularFile(file)) return false;
        long mtime = readMtime();
        if (mtime <= 0 || mtime == lastKnownMtime) return false;
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            Store loaded = GSON.fromJson(json, Store.class);
            if (loaded != null && loaded.ordersByUser != null) {
                this.store = loaded;
                syncNextOrderNumber();
                this.lastKnownMtime = mtime;
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private long readMtime() {
        try {
            return Files.isRegularFile(file) ? Files.getLastModifiedTime(file).toMillis() : -1L;
        } catch (IOException e) {
            return -1L;
        }
    }

    private void loadOrSeed() {
        if (Files.isRegularFile(file)) {
            try {
                String json = Files.readString(file, StandardCharsets.UTF_8);
                Store loaded = GSON.fromJson(json, Store.class);
                if (loaded != null && loaded.ordersByUser != null) {
                    this.store = loaded;
                    syncNextOrderNumber();
                    this.lastKnownMtime = readMtime();
                    return;
                }
            } catch (Exception ignored) {}
        }

        this.store = new Store();
        String defaultBranch = AppSettings.BRANCHES.get(0);

        CoffeeConfig sabriLatte = CoffeeConfig.of(MenuRepository.byId("latte"))
                .size(Size.MEDIUM)
                .milk(MilkType.OAT)
                .syrup(Syrup.VANILLA, 1)
                .build();
        Order sabriOrder = new Order(
                store.nextOrderNumber++,
                List.of(new CartItem(sabriLatte, 1)),
                153.0,
                "Kredi / Banka Kartı",
                true,
                "USR-1001",
                "sabri@coffeejava.app",
                "Sabri Yılmaz",
                defaultBranch,
                LocalDateTime.of(2026, 12, 22, 16, 45),
                OrderStatus.DELIVERED
        );

        CoffeeConfig basriAmericano = CoffeeConfig.of(MenuRepository.byId("americano"))
                .size(Size.LARGE)
                .build();
        Order basriOrder = new Order(
                store.nextOrderNumber++,
                List.of(new CartItem(basriAmericano, 1)),
                125.0,
                "Nakit (Kasada)",
                true,
                "BSR-1001",
                "barista@coffeejava.app",
                "Basri Arın",
                defaultBranch,
                LocalDateTime.of(2026, 12, 22, 17, 10),
                OrderStatus.DELIVERED
        );

        store.ordersByUser.put("USR-1001", new ArrayList<>(List.of(toRecord(sabriOrder))));
        store.ordersByUser.put("BSR-1001", new ArrayList<>(List.of(toRecord(basriOrder))));
        save();
    }

    private void syncNextOrderNumber() {
        int max = 1044;
        for (List<OrderRecord> list : store.ordersByUser.values()) {
            if (list == null) continue;
            for (OrderRecord r : list) {
                if (r != null && r.number > max) max = r.number;
            }
        }
        if (store.nextOrderNumber <= max) {
            store.nextOrderNumber = max + 1;
        }
    }

    private static String normalizeUserId(String userId) {
        return userId == null ? "" : userId.trim().toUpperCase(Locale.ROOT);
    }

    private static OrderRecord toRecord(Order order) {
        OrderRecord r = new OrderRecord();
        r.number = order.number();
        r.userId = normalizeUserId(order.userId());
        r.customerName = order.customerName();
        r.customerEmail = order.customerEmail();
        r.branch = order.branch();
        r.paymentName = order.paymentName();
        r.total = order.total();
        r.status = order.status().name();
        r.createdAt = order.createdAt().format(TS_FMT);
        for (CartItem ci : order.items()) {
            CoffeeConfig cfg = ci.config();
            ItemRecord ir = new ItemRecord();
            ir.itemId = cfg.item().id();
            ir.itemName = cfg.item().name();
            ir.quantity = ci.quantity();
            ir.size = cfg.size().name();
            ir.milk = cfg.milk().name();
            ir.shots = cfg.shots();
            cfg.syrups().forEach((syrup, pumps) -> {
                if (pumps != null && pumps > 0) ir.syrups.put(syrup.name(), pumps);
            });
            ir.sweetness = cfg.sweetness().name();
            cfg.extras().forEach(ex -> ir.extras.add(ex.name()));
            r.items.add(ir);
        }
        return r;
    }

    private static Order fromRecord(String bucketUserId, OrderRecord r) {
        if (r == null) return null;
        List<CartItem> cartItems = new ArrayList<>();
        if (r.items != null) {
            for (ItemRecord ir : r.items) {
                CartItem ci = fromItemRecord(ir);
                if (ci != null) cartItems.add(ci);
            }
        }
        if (cartItems.isEmpty()) return null;

        String uid = (r.userId == null || r.userId.isBlank()) ? normalizeUserId(bucketUserId) : normalizeUserId(r.userId);
        OrderStatus status = parseEnum(OrderStatus.class, r.status, OrderStatus.DELIVERED);
        LocalDateTime createdAt = parseDateTime(r.createdAt);
        String branch = (r.branch == null || r.branch.isBlank()) ? AppSettings.BRANCHES.get(0) : r.branch;

        return new Order(
                r.number,
                cartItems,
                r.total,
                r.paymentName,
                true,
                uid,
                r.customerEmail,
                r.customerName,
                branch,
                createdAt,
                status
        );
    }

    private static CartItem fromItemRecord(ItemRecord ir) {
        if (ir == null) return null;
        MenuItem menuItem = MenuRepository.all().stream()
                .filter(m -> m.id().equalsIgnoreCase(ir.itemId))
                .findFirst()
                .orElse(MenuRepository.all().get(0));

        CoffeeConfig.Builder b = CoffeeConfig.of(menuItem)
                .size(parseEnum(Size.class, ir.size, Size.MEDIUM))
                .milk(parseEnum(MilkType.class, ir.milk, menuItem.defaultMilk()))
                .shots(ir.shots > 0 ? ir.shots : menuItem.defaultShots())
                .sweetness(parseEnum(Sweetness.class, ir.sweetness, Sweetness.MEDIUM));

        if (ir.syrups != null) {
            ir.syrups.forEach((k, pumps) -> {
                Syrup syrup = parseEnum(Syrup.class, k, null);
                if (syrup != null && pumps != null && pumps > 0) b.syrup(syrup, pumps);
            });
        }
        if (ir.extras != null) {
            for (String exName : ir.extras) {
                Extra extra = parseEnum(Extra.class, exName, null);
                if (extra != null) b.extra(extra, true);
            }
        }
        return new CartItem(b.build(), Math.max(1, ir.quantity));
    }

    private static LocalDateTime parseDateTime(String text) {
        if (text == null || text.isBlank()) return LocalDateTime.now();
        try {
            return LocalDateTime.parse(text.trim(), TS_FMT);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String name, E fallback) {
        if (name == null || name.isBlank()) return fallback;
        try {
            return Enum.valueOf(type, name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
