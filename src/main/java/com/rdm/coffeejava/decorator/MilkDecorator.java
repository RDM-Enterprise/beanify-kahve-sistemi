package com.rdm.coffeejava.decorator;

import com.rdm.coffeejava.model.MilkType;

public final class MilkDecorator extends BeverageDecorator {
    private final MilkType milk;

    public MilkDecorator(Beverage inner, MilkType milk) { super(inner); this.milk = milk; }

    @Override protected double extraPrice() { return milk.price(); }
    @Override protected int extraCalories() { return milk.calories(); }
    @Override protected String tag() { return milk == MilkType.NONE ? null : milk.label(); }
}
