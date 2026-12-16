package com.rdm.beanify.decorator;

import com.rdm.beanify.model.MilkType;

public final class MilkDecorator extends BeverageDecorator {
    private final MilkType milk;

    public MilkDecorator(Beverage inner, MilkType milk) { super(inner); this.milk = milk; }

    @Override protected double extraPrice() { return milk.price(); }
    @Override protected int extraCalories() { return milk.calories(); }
    @Override protected String tag() { return milk == MilkType.NONE ? null : milk.label(); }
}
