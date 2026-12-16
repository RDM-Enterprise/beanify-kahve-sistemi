package com.rdm.beanify.service;

import com.rdm.beanify.model.*;

import java.util.*;
import java.util.function.Consumer;

/**
 * Siparişleri ve barista kuyruğunu yönetir. <b>Singleton</b> + <b>Observer</b>:
 * durum değişince takip ekranı, barista paneli ve bildirimler haberdar edilir.
 */
public final class OrderService {
    private static final OrderService INSTANCE = new OrderService();

    private final List<Order> orders = new ArrayList<>();
    private final List<Consumer<Order>> listeners = new ArrayList<>();
    private int nextNumber = 1045;

    private OrderService() {
        seedDemoOrders();
    }

    public static OrderService get() { return INSTANCE; }

    private void seedDemoOrders() {
        CoffeeConfig icedLatte = CoffeeConfig.of(MenuRepository.byId("iced_latte")).size(Size.LARGE).build();
        Order o1 = new Order(nextNumber++, List.of(new CartItem(icedLatte, 1)), 155, "Nakit (Kasada)", false);
        o1.setStatus(OrderStatus.PREPARING);
        orders.add(o1);

        CoffeeConfig mocha = CoffeeConfig.of(MenuRepository.byId("mocha")).extra(Extra.CREAM, true).build();
        orders.add(new Order(nextNumber++, List.of(new CartItem(mocha, 1)), 160, "Beanify Pay / QR", false));
    }

    public void addListener(Consumer<Order> l) { listeners.add(l); }

    private void fire(Order o) { new ArrayList<>(listeners).forEach(l -> l.accept(o)); }

    public Order place(List<CartItem> items, double total, String paymentName) {
        Order order = new Order(nextNumber++, items, total, paymentName, true);
        orders.add(order);
        fire(order);
        return order;
    }

    public void advance(Order order) {
        if (order.status().isFinal()) return;
        order.advance();
        fire(order);
    }

    /** Barista simülasyonu: en eski aktif siparişi bir adım ilerletir. */
    public void advanceOldest() {
        activeQueue().stream().findFirst().ifPresent(this::advance);
    }

    public List<Order> activeQueue() {
        return orders.stream().filter(o -> !o.status().isFinal())
                .sorted(Comparator.comparingInt(Order::number)).toList();
    }

    public List<Order> all() { return Collections.unmodifiableList(orders); }

    public List<Order> customerOrders() {
        return orders.stream().filter(Order::isCustomerOrder)
                .sorted(Comparator.comparingInt(Order::number).reversed()).toList();
    }

    public Optional<Order> latestCustomerOrder() {
        return customerOrders().stream().findFirst();
    }

    public long countBy(OrderStatus s) { return orders.stream().filter(o -> o.status() == s).count(); }
}
