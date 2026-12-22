package com.rdm.coffeejava.service;

import com.rdm.coffeejava.model.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Siparişleri, kullanıcıya özel kalıcı sipariş geçmişini ({@code data/orders.json})
 * ve barista kuyruğunu yönetir. <b>Singleton</b> + <b>Observer</b>:
 * durum değişince takip ekranı, profil geçmişi, barista paneli ve bildirimler güncellenir.
 */
public final class OrderService {
    private static final OrderService INSTANCE = createDefault();

    private final OrderRepository repository;
    private final Supplier<User> currentUserSupplier;
    private final List<Order> orders = new ArrayList<>();
    private final List<Consumer<Order>> listeners = new ArrayList<>();
    private int transientNextNumber = 9000;
    private Integer lastUpdatedOrderNumber;

    public OrderService(OrderRepository repository) {
        this(repository, AuthService.get()::currentUser);
    }

    public OrderService(OrderRepository repository, Supplier<User> currentUserSupplier) {
        this.repository = Objects.requireNonNull(repository);
        this.currentUserSupplier = Objects.requireNonNull(currentUserSupplier);
        this.orders.addAll(repository.loadAllOrders());
    }

    private static OrderService createDefault() {
        OrderRepository repo = new OrderRepository();
        for (User u : AuthService.get().repository().all()) {
            repo.ensureUser(u.id());
        }
        OrderService service = new OrderService(repo, AuthService.get()::currentUser);
        AuthService.get().addListener(() -> {
            User current = AuthService.get().currentUser();
            if (current != null) repo.ensureUser(current.id());
        });
        return service;
    }

    public static OrderService get() { return INSTANCE; }

    public OrderRepository repository() { return repository; }

    public void addListener(Consumer<Order> l) { listeners.add(l); }

    private void fire(Order o) { new ArrayList<>(listeners).forEach(l -> l.accept(o)); }

    public synchronized Integer lastUpdatedOrderNumber() { return lastUpdatedOrderNumber; }

    public synchronized Order place(List<CartItem> items, double total, String paymentName) {
        return placeFor(currentUserSupplier.get(), items, total, paymentName, AppSettings.get().branch());
    }

    public synchronized Order placeFor(User user, List<CartItem> items, double total, String paymentName, String branch) {
        String effectiveBranch = (branch == null || branch.isBlank()) ? AppSettings.get().branch() : branch;
        Order order;
        if (user != null && user.id() != null && !user.id().isBlank()) {
            int num = repository.allocateNextOrderNumber();
            order = new Order(
                    num,
                    items,
                    total,
                    paymentName,
                    true,
                    user.id(),
                    user.email(),
                    user.name(),
                    effectiveBranch,
                    LocalDateTime.now(),
                    OrderStatus.RECEIVED
            );
            orders.add(order);
            repository.saveOrder(order);
        } else {
            order = new Order(
                    transientNextNumber++,
                    items,
                    total,
                    paymentName,
                    false,
                    "",
                    "",
                    "Misafir",
                    effectiveBranch,
                    LocalDateTime.now(),
                    OrderStatus.RECEIVED
            );
            orders.add(order);
        }
        lastUpdatedOrderNumber = order.number();
        fire(order);
        return order;
    }

    public synchronized void advance(Order order) {
        if (order == null || order.status().isFinal()) return;
        order.advance();
        if (order.isCustomerOrder() && !order.userId().isBlank()) {
            repository.saveOrder(order);
        }
        lastUpdatedOrderNumber = order.number();
        fire(order);
    }

    /**
     * Disk üzerindeki {@code data/orders.json} dosyası başka bir pencere veya süreç tarafından
     * güncellendiyse bellek içi sipariş listesini senkronize eder ve dinleyicileri tetikler.
     */
    public boolean syncFromDisk() {
        Order changedToNotify = null;
        synchronized (this) {
            if (!repository.reloadIfModifiedOnDisk()) return false;
            Map<Integer, OrderStatus> previousStatuses = new HashMap<>();
            for (Order existing : orders) {
                previousStatuses.put(existing.number(), existing.status());
            }
            List<Order> guests = orders.stream().filter(o -> !o.isCustomerOrder()).toList();
            List<Order> reloaded = repository.loadAllOrders();

            orders.clear();
            orders.addAll(reloaded);
            orders.addAll(guests);

            for (Order o : reloaded) {
                OrderStatus prev = previousStatuses.get(o.number());
                if (prev == null || prev != o.status()) {
                    lastUpdatedOrderNumber = o.number();
                    changedToNotify = o;
                }
            }
            if (changedToNotify == null && !reloaded.isEmpty()) {
                changedToNotify = reloaded.get(reloaded.size() - 1);
            }
        }
        if (changedToNotify != null) {
            fire(changedToNotify);
        }
        return true;
    }

    /** Hesabı silinen kullanıcının bellekteki ve diskteki siparişlerini temizler. */
    public synchronized void removeOrdersForUser(User user) {
        if (user == null) return;
        orders.removeIf(o -> o.belongsTo(user));
        if (user.id() != null && !user.id().isBlank()) {
            repository.deleteUserOrders(user.id());
        }
    }

    public synchronized List<Order> activeQueue() {
        return orders.stream().filter(o -> !o.status().isFinal())
                .sorted(Comparator.comparingInt(Order::number)).toList();
    }

    public synchronized List<Order> all() { return List.copyOf(orders); }

    /** Aktif oturumdaki kullanıcının yalnızca kendisine ait sipariş geçmişini yeniden eskiye sıralar. */
    public synchronized List<Order> customerOrders() {
        return ordersForUser(currentUserSupplier.get());
    }

    /** Belirtilen kullanıcıya özel sipariş geçmişini yeniden eskiye sıralar. */
    public synchronized List<Order> ordersForUser(User user) {
        if (user == null) return List.of();
        return orders.stream()
                .filter(o -> o.belongsTo(user))
                .sorted(Comparator.comparingInt(Order::number).reversed())
                .toList();
    }

    /** Kullanıcının henüz teslim edilmemiş aktif siparişlerini döndürür. */
    public synchronized List<Order> activeOrdersForUser(User user) {
        if (user == null) return List.of();
        return orders.stream()
                .filter(o -> o.belongsTo(user) && !o.status().isFinal())
                .sorted(Comparator.comparingInt(Order::number).reversed())
                .toList();
    }

    /**
     * Sipariş Takip üst kartında gösterilecek siparişi belirler:
     * <ul>
     *   <li>Normal müşterilerde önce aktif (teslim edilmemiş) kendi siparişlerine öncelik verir;
     *       birden fazla aktif sipariş varsa en son güncellenen veya seçilen aktif siparişi gösterir.
     *       Aktif siparişi kalmadıysa en son teslim edilen siparişini gösterir.</li>
     *   <li>Barista ({@code BSR-...}) hesaplarında seçilen veya en son güncellenen kuyruk siparişini,
     *       yoksa aktif kuyruktaki siparişi gösterir (eski teslim edilmiş seed siparişte takılı kalmaz).</li>
     * </ul>
     */
    public synchronized Optional<Order> trackedOrder(Integer selectedOrderNumber) {
        User user = currentUserSupplier.get();
        if (user == null) return Optional.empty();

        if (user.canAccessBaristaPanel()) {
            if (selectedOrderNumber != null) {
                Optional<Order> selected = findByNumber(selectedOrderNumber);
                if (selected.isPresent()) return selected;
            }
            List<Order> active = activeQueue();
            if (lastUpdatedOrderNumber != null) {
                Optional<Order> touched = findByNumber(lastUpdatedOrderNumber);
                if (touched.isPresent() && (!touched.get().status().isFinal() || active.isEmpty())) {
                    return touched;
                }
            }
            if (!active.isEmpty()) {
                return active.stream()
                        .max(Comparator.comparingInt((Order o) -> o.status().ordinal())
                                .thenComparingInt(Order::number));
            }
            return orders.stream().max(Comparator.comparingInt(Order::number));
        }

        // Normal müşteri: yalnızca kendisine ait siparişler
        List<Order> mineAll = ordersForUser(user);
        if (mineAll.isEmpty()) return Optional.empty();

        if (selectedOrderNumber != null) {
            Optional<Order> selectedMine = mineAll.stream()
                    .filter(o -> o.number() == selectedOrderNumber)
                    .findFirst();
            if (selectedMine.isPresent()) return selectedMine;
        }

        List<Order> mineActive = activeOrdersForUser(user);
        if (!mineActive.isEmpty()) {
            if (lastUpdatedOrderNumber != null) {
                Optional<Order> touchedActive = mineActive.stream()
                        .filter(o -> o.number() == lastUpdatedOrderNumber)
                        .findFirst();
                if (touchedActive.isPresent()) return touchedActive;
            }
            return mineActive.stream()
                    .max(Comparator.comparingInt((Order o) -> o.status().ordinal())
                            .thenComparingInt(Order::number));
        }

        return Optional.of(mineAll.get(0));
    }

    private Optional<Order> findByNumber(int number) {
        return orders.stream().filter(o -> o.number() == number).findFirst();
    }

    public Optional<Order> latestCustomerOrder() {
        User u = currentUserSupplier.get();
        List<Order> active = activeOrdersForUser(u);
        if (!active.isEmpty()) return Optional.of(active.get(0));
        return customerOrders().stream().findFirst();
    }

    public synchronized long countBy(OrderStatus s) {
        return orders.stream().filter(o -> o.status() == s).count();
    }
}
