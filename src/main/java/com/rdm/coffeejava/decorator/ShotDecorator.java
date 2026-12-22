package com.rdm.coffeejava.decorator;

/** Varsayılan shot sayısından fark kadar ücret/kalori ekler. */
public final class ShotDecorator extends BeverageDecorator {
    public static final double PRICE_PER_SHOT = 12;
    private final int diff;
    private final int total;

    public ShotDecorator(Beverage inner, int total, int defaultShots) {
        super(inner);
        this.total = total;
        this.diff = total - defaultShots;
    }

    @Override protected double extraPrice() { return Math.max(0, diff) * PRICE_PER_SHOT; }
    @Override protected int extraCalories() { return diff * 5; }

    @Override
    protected String tag() {
        if (diff > 0) return "+" + diff + " Shot";
        if (diff < 0) return total + " Shot (Hafif)";
        return null;
    }
}
