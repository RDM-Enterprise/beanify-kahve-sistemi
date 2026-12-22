package com.rdm.coffeejava.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public final class Order {
    private final int number;
    private final List<CartItem> items;
    private final double total;
    private final String paymentName;
    private final boolean customerOrder;
    private final String customerEmail;
    private final String customerName;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private OrderStatus status = OrderStatus.RECEIVED;

    public Order(int number, List<CartItem> items, double total, String paymentName,
                 boolean customerOrder, String customerEmail, String customerName) {
        this.number = number;
        this.items = items.stream().map(CartItem::copy).toList();
        this.total = total;
        this.paymentName = paymentName;
        this.customerOrder = customerOrder;
        this.customerEmail = customerEmail == null ? "" : customerEmail;
        this.customerName = customerName == null ? "" : customerName;
    }

    public int number() { return number; }
    public List<CartItem> items() { return items; }
    public double total() { return total; }
    public String paymentName() { return paymentName; }
    public boolean isCustomerOrder() { return customerOrder; }
    public String customerEmail() { return customerEmail; }
    public String customerName() { return customerName; }
    public LocalDateTime createdAt() { return createdAt; }
    public OrderStatus status() { return status; }

    public boolean belongsTo(User user) {
        if (!customerOrder) return false;
        if (user == null || customerEmail.isBlank()) return true;
        return customerEmail.equalsIgnoreCase(user.email());
    }

    public void setStatus(OrderStatus status) { this.status = status; }

    public void advance() { status = status.next(); }

    public int itemCount() { return items.stream().mapToInt(CartItem::quantity).sum(); }

    /** Tahmini kalan süre (dakika). */
    public int estimatedMinutes() {
        return switch (status) {
            case RECEIVED -> 2 + itemCount() * 2;
            case PREPARING -> Math.max(2, itemCount() + 1);
            case READY, DELIVERED -> 0;
        };
    }

    /** "Cappuccino [Orta Boy, Yulaf Sütü] +1 ürün" gibi kısa özet. */
    public String summary() {
        if (items.isEmpty()) return "-";
        CartItem first = items.get(0);
        List<String> tags = first.beverage().tags();
        String s = (first.quantity() > 1 ? first.quantity() + "x " : "") + first.config().item().name()
                + (tags.isEmpty() ? "" : " [" + String.join(", ", tags) + "]");
        if (items.size() > 1) s += "  +" + (items.size() - 1) + " ürün";
        return s;
    }

    public String productNames() {
        return items.stream().map(i -> i.quantity() + "x " + i.config().item().name())
                .collect(Collectors.joining(", "));
    }
}
