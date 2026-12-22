package com.rdm.coffeejava.model;

public enum Syrup {
    VANILLA("Vanilya Şurubu", "Vanilya", 8, 20),
    CARAMEL("Karamel Şurubu", "Karamel", 8, 25),
    HAZELNUT("Fındık Şurubu", "Fındık", 8, 22);

    public static final int MAX_PUMPS = 4;

    private final String label;
    private final String shortLabel;
    private final double pricePerPump;
    private final int caloriesPerPump;

    Syrup(String label, String shortLabel, double pricePerPump, int caloriesPerPump) {
        this.label = label;
        this.shortLabel = shortLabel;
        this.pricePerPump = pricePerPump;
        this.caloriesPerPump = caloriesPerPump;
    }

    public String label() { return label; }
    public String shortLabel() { return shortLabel; }
    public double pricePerPump() { return pricePerPump; }
    public int caloriesPerPump() { return caloriesPerPump; }
}
