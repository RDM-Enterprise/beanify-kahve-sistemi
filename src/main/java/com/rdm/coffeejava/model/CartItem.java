package com.rdm.coffeejava.model;

import com.rdm.coffeejava.decorator.Beverage;
import com.rdm.coffeejava.decorator.BeverageFactory;

import java.util.UUID;

/** Sepetteki bir satır: özelleştirilmiş kahve + adet. */
public final class CartItem {
    private final String id = UUID.randomUUID().toString();
    private CoffeeConfig config;
    private Beverage beverage;
    private int quantity;

    public CartItem(CoffeeConfig config, int quantity) {
        setConfig(config);
        this.quantity = Math.max(1, quantity);
    }

    public CartItem copy() { return new CartItem(config, quantity); }

    public String id() { return id; }
    public CoffeeConfig config() { return config; }
    public Beverage beverage() { return beverage; }
    public int quantity() { return quantity; }

    public void setConfig(CoffeeConfig config) {
        this.config = config;
        this.beverage = BeverageFactory.create(config);
    }

    public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }

    public double unitPrice() { return beverage.price(); }
    public double lineTotal() { return unitPrice() * quantity; }
    public double baseTotal() { return config.item().basePrice() * quantity; }
}
