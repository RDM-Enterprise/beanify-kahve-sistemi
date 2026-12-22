package com.rdm.coffeejava.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class Order {
    private final int number;
    private final List<CartItem> items;
    private final double total;
    private final String paymentName;
    private final boolean customerOrder;
    private final String userId;
    private final String customerEmail;
    private final String customerName;
    private final String branch;
    private final LocalDateTime createdAt;
    private OrderStatus status;

    public Order(int number, List<CartItem> items, double total, String paymentName,
                 boolean customerOrder, String customerEmail, String customerName) {
        this(number, items, total, paymentName, customerOrder, "", customerEmail, customerName,
                "", LocalDateTime.now(), OrderStatus.RECEIVED);
    }

    public Order(int number, List<CartItem> items, double total, String paymentName,
                 boolean customerOrder, String userId, String customerEmail, String customerName,
                 String branch, LocalDateTime createdAt, OrderStatus status) {
        this.number = number;
        this.items = items.stream().map(CartItem::copy).toList();
        this.total = total;
        this.paymentName = paymentName == null ? "" : paymentName;
        this.customerOrder = customerOrder;
        this.userId = userId == null ? "" : userId.trim();
        this.customerEmail = customerEmail == null ? "" : customerEmail.trim();
        this.customerName = customerName == null ? "" : customerName.trim();
        this.branch = branch == null ? "" : branch.trim();
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        this.status = Objects.requireNonNullElse(status, OrderStatus.RECEIVED);
    }

    public int number() { return number; }
    public List<CartItem> items() { return items; }
    public double total() { return total; }
    public String paymentName() { return paymentName; }
    public boolean isCustomerOrder() { return customerOrder; }
    public String userId() { return userId; }
    public String customerEmail() { return customerEmail; }
    public String customerName() { return customerName; }
    public String branch() { return branch; }
    public LocalDateTime createdAt() { return createdAt; }
    public OrderStatus status() { return status; }

    /** Siparişin yalnızca ilgili kullanıcıya ait olup olmadığını kontrol eder. */
    public boolean belongsTo(User user) {
        if (!customerOrder || user == null) return false;
        if (!userId.isBlank() && user.id() != null && !user.id().isBlank()) {
            return userId.equalsIgnoreCase(user.id().trim());
        }
        return !customerEmail.isBlank() && customerEmail.equalsIgnoreCase(user.email());
    }

    public void setStatus(OrderStatus status) {
        this.status = Objects.requireNonNullElse(status, OrderStatus.RECEIVED);
    }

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

    /** Sipariş geçmişi tablosu için tüm ürünleri ve özelleştirmelerini listeler. */
    public String detailedItems() {
        if (items.isEmpty()) return "-";
        return items.stream().map(i -> {
            List<String> tags = i.beverage().tags();
            return i.quantity() + "x " + i.config().item().name()
                    + (tags.isEmpty() ? "" : " [" + String.join(", ", tags) + "]");
        }).collect(Collectors.joining(", "));
    }
}
