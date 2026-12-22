package com.rdm.coffeejava.model;

/**
 * Menüdeki temel kahve ürünü.
 * {@code image} alanı {@code src/main/resources/images/coffees/} altındaki PNG/JPG dosya adını belirtir
 * (örn. {@code "latte.jpg"} veya {@code "yeni_kahve.png"}).
 */
public record MenuItem(
        String id,
        String name,
        Category category,
        double basePrice,
        int baseCalories,
        String image,
        boolean cold,
        MilkType defaultMilk,
        int defaultShots,
        String description) {

    public boolean isCold() { return cold; }

    public boolean isMatcha() { return id.startsWith("matcha"); }
}
