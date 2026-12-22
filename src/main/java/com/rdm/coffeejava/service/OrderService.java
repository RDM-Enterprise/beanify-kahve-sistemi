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
        // data/users.json içindeki mevcut tüm kullanıcıların orders.json'da kaydı bulunsun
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
        fire(order);
        return order;
    }

    public synchronized void advance(Order order) {
        if (order == null || order.status().isFinal()) return;
        order.advance();
        if (order.isCustomerOrder() && !order.userId().isBlank()) {
            repository.saveOrder(order);
        }
        fire(order);
    }

    /** Barista simülasyonu: en eski aktif siparişi bir adım ilerletir. */
    public void advanceOldest() {
        activeQueue().stream().findFirst().ifPresent(this::advance);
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

    public Optional<Order> latestCustomerOrder() {
        return customerOrders().stream().findFirst();
    }

    public synchronized long countBy(OrderStatus s) {
        return orders.stream().filter(o -> o.status() == s).count();
    }
}
