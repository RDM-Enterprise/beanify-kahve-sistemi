package com.rdm.coffeejava.model;

public enum Size {
    SMALL("S", "250ml", "Küçük Boy", 0, 0),
    MEDIUM("M", "350ml", "Orta Boy", 15, 40),
    LARGE("L", "450ml", "Büyük Boy", 25, 80);

    private final String code;
    private final String volume;
    private final String label;
    private final double priceDelta;
    private final int calorieDelta;

    Size(String code, String volume, String label, double priceDelta, int calorieDelta) {
        this.code = code;
        this.volume = volume;
        this.label = label;
        this.priceDelta = priceDelta;
        this.calorieDelta = calorieDelta;
    }

    public String code() { return code; }
    public String volume() { return volume; }
    public String label() { return label; }
    public double priceDelta() { return priceDelta; }
    public int calorieDelta() { return calorieDelta; }
}
