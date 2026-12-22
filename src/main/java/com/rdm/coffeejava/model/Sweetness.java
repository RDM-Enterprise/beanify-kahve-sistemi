package com.rdm.coffeejava.model;

public enum Sweetness {
    LOW("Az", 0),
    MEDIUM("Orta", 15),
    HIGH("Çok", 35);

    private final String label;
    private final int calories;

    Sweetness(String label, int calories) {
        this.label = label;
        this.calories = calories;
    }

    public String label() { return label; }
    public int calories() { return calories; }
}
