package com.rdm.beanify.model;

import java.awt.Color;

/**
 * Menüdeki temel ürün. Görsel çizim için sıvı ve üst katman renklerini de taşır.
 */
public record MenuItem(
        String id,
        String name,
        Category category,
        double basePrice,
        int baseCalories,
        CupStyle cupStyle,
        Color liquid,
        Color top,
        boolean latteArt,
        MilkType defaultMilk,
        int defaultShots,
        String description) {

    public boolean isCold() { return cupStyle == CupStyle.GLASS; }

    public boolean isMatcha() { return id.startsWith("matcha"); }
}
