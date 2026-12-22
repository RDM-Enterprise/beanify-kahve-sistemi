package com.rdm.coffeejava.model;

/** Menüdeki kahve kategorileri. */
public enum Category {
    ALL("Tüm Kahveler"),
    ESPRESSO("Espresso"),
    LATTE("Latte"),
    COLD("Soğuk Kahveler"),
    SPECIAL("Özel Tarifler");

    private final String label;

    Category(String label) { this.label = label; }

    public String label() { return label; }
}
