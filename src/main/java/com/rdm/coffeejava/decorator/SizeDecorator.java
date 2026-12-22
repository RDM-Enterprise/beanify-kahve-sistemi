package com.rdm.coffeejava.decorator;

import com.rdm.coffeejava.model.Size;

public final class SizeDecorator extends BeverageDecorator {
    private final Size size;

    public SizeDecorator(Beverage inner, Size size) { super(inner); this.size = size; }

    @Override protected double extraPrice() { return size.priceDelta(); }
    @Override protected int extraCalories() { return size.calorieDelta(); }
    @Override protected String tag() { return size.label(); }
}
