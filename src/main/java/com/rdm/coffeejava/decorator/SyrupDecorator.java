package com.rdm.coffeejava.decorator;

import com.rdm.coffeejava.model.Syrup;

public final class SyrupDecorator extends BeverageDecorator {
    private final Syrup syrup;
    private final int pumps;

    public SyrupDecorator(Beverage inner, Syrup syrup, int pumps) {
        super(inner);
        this.syrup = syrup;
        this.pumps = pumps;
    }

    @Override protected double extraPrice() { return syrup.pricePerPump() * pumps; }
    @Override protected int extraCalories() { return syrup.caloriesPerPump() * pumps; }
    @Override protected String tag() { return syrup.shortLabel() + (pumps > 1 ? " x" + pumps : ""); }
}
