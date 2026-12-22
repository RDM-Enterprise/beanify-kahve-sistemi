package com.rdm.coffeejava.decorator;

import java.util.ArrayList;
import java.util.List;

/** Soyut decorator: sarmaladığı içeceğe fiyat, kalori ve etiket ekler. */
public abstract class BeverageDecorator implements Beverage {
    protected final Beverage inner;

    protected BeverageDecorator(Beverage inner) { this.inner = inner; }

    protected abstract double extraPrice();
    protected abstract int extraCalories();
    /** Etiket yoksa null döner. */
    protected abstract String tag();

    @Override public String name() { return inner.name(); }
    @Override public double price() { return inner.price() + extraPrice(); }
    @Override public int calories() { return inner.calories() + extraCalories(); }

    @Override
    public List<String> tags() {
        List<String> list = new ArrayList<>(inner.tags());
        String t = tag();
        if (t != null) list.add(t);
        return list;
    }
}
