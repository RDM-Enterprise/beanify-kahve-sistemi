package com.rdm.beanify.decorator;

import com.rdm.beanify.model.Sweetness;

public final class SweetnessDecorator extends BeverageDecorator {
    private final Sweetness sweetness;

    public SweetnessDecorator(Beverage inner, Sweetness sweetness) { super(inner); this.sweetness = sweetness; }

    @Override protected double extraPrice() { return 0; }
    @Override protected int extraCalories() { return sweetness.calories(); }
    @Override protected String tag() { return sweetness == Sweetness.MEDIUM ? null : sweetness.label() + " Tatlı"; }
}
