package com.rdm.coffeejava.model;

public enum MilkType {
    WHOLE("Tam Yağlı", 0, 60),
    OAT("Yulaf Sütü", 10, 50),
    ALMOND("Badem Sütü", 12, 30),
    LACTOSE_FREE("Laktozsuz", 8, 55),
    NONE("Sütsüz", 0, 0);

    private final String label;
    private final double price;
    private final int calories;

    MilkType(String label, double price, int calories) {
        this.label = label;
        this.price = price;
        this.calories = calories;
    }

    public String label() { return label; }
    public double price() { return price; }
    public int calories() { return calories; }
}
