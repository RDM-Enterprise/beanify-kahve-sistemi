package com.rdm.beanify.decorator;

import com.rdm.beanify.model.Extra;

public final class ExtraDecorator extends BeverageDecorator {
    private final Extra extra;

    public ExtraDecorator(Beverage inner, Extra extra) { super(inner); this.extra = extra; }

    @Override protected double extraPrice() { return extra.price(); }
    @Override protected int extraCalories() { return extra.calories(); }
    @Override protected String tag() { return extra.label(); }
}
