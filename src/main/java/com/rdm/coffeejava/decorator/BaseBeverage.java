package com.rdm.coffeejava.decorator;

import com.rdm.coffeejava.model.MenuItem;

import java.util.List;

/** Somut bileşen: menüdeki ürünün yalın hali. */
public final class BaseBeverage implements Beverage {
    private final MenuItem item;

    public BaseBeverage(MenuItem item) { this.item = item; }

    @Override public String name() { return item.name(); }
    @Override public double price() { return item.basePrice(); }
    @Override public int calories() { return item.baseCalories(); }
    @Override public List<String> tags() { return List.of(); }
}
