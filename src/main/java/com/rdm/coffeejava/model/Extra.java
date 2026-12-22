package com.rdm.coffeejava.model;

public enum Extra {
    CINNAMON("Tarçın", 0, 3),
    CREAM("Krema", 10, 50),
    CHOCOLATE_SAUCE("Çikolata Sosu", 8, 40),
    EXTRA_ICE("Ekstra Buz", 0, 0);

    private final String label;
    private final double price;
    private final int calories;

    Extra(String label, double price, int calories) {
        this.label = label;
        this.price = price;
        this.calories = calories;
    }

    public String label() { return label; }
    public double price() { return price; }
    public int calories() { return calories; }
}
