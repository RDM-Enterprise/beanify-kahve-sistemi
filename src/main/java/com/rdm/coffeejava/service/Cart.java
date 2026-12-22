package com.rdm.coffeejava.service;

import com.rdm.coffeejava.model.CartItem;
import com.rdm.coffeejava.model.CoffeeConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Alışveriş sepeti. <b>Singleton</b> (uygulamada tek sepet) ve <b>Observer</b>
 * (sepet değiştiğinde dinleyen tüm ekranlar güncellenir).
 */
public final class Cart {
    private static final Cart INSTANCE = new Cart();

    private final List<CartItem> items = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private Discount discount = Discount.NONE;
    private boolean useFreeCoffeeReward = false;

    private Cart() {}

    public static Cart get() { return INSTANCE; }

    public void addListener(Runnable l) { listeners.add(l); }

    private void fire() { new ArrayList<>(listeners).forEach(Runnable::run); }

    public void add(CoffeeConfig config, int qty) {
        for (CartItem i : items) {
            if (i.config().equals(config)) {
                i.setQuantity(i.quantity() + qty);
                fire();
                return;
            }
        }
        items.add(new CartItem(config, qty));
        fire();
    }

    public void replace(CartItem item, CoffeeConfig config) {
        item.setConfig(config);
        fire();
    }

    public void setQuantity(CartItem item, int qty) {
        if (qty <= 0) items.remove(item); else item.setQuantity(qty);
        if (items.isEmpty()) useFreeCoffeeReward = false;
        fire();
    }

    public void remove(CartItem item) {
        items.remove(item);
        if (items.isEmpty()) useFreeCoffeeReward = false;
        fire();
    }

    public void clear() {
        items.clear();
        discount = Discount.NONE;
        useFreeCoffeeReward = false;
        fire();
    }

    public void applyDiscount(Discount d) {
        this.discount = d == null ? Discount.NONE : d;
        fire();
    }

    public void setUseFreeCoffeeReward(boolean use) {
        boolean next = use && !items.isEmpty();
        if (this.useFreeCoffeeReward != next) {
            this.useFreeCoffeeReward = next;
            fire();
        }
    }

    public boolean useFreeCoffeeReward() { return useFreeCoffeeReward && !items.isEmpty(); }
    public Discount discount() { return discount; }
    public List<CartItem> items() { return Collections.unmodifiableList(items); }
    public boolean isEmpty() { return items.isEmpty(); }
    public int count() { return items.stream().mapToInt(CartItem::quantity).sum(); }

    /** Ürünlerin özelleştirmesiz fiyatları toplamı. */
    public double baseTotal() { return items.stream().mapToDouble(CartItem::baseTotal).sum(); }
    /** Özelleştirmelerden gelen ek ücretler. */
    public double extrasTotal() { return subtotal() - baseTotal(); }
    public double subtotal() { return items.stream().mapToDouble(CartItem::lineTotal).sum(); }

    /** 1000 puanlık ücretsiz kahve ödülü aktifse sepetteki 1 kahvenin bedelini düşer. */
    public double freeCoffeeDiscountAmount() {
        if (!useFreeCoffeeReward()) return 0;
        return items.stream().mapToDouble(CartItem::unitPrice).max().orElse(0);
    }

    public double discountAmount() {
        double afterReward = Math.max(0, subtotal() - freeCoffeeDiscountAmount());
        return discount.amountFor(afterReward);
    }

    public double total() {
        return Math.max(0, subtotal() - freeCoffeeDiscountAmount() - discountAmount());
    }
}
