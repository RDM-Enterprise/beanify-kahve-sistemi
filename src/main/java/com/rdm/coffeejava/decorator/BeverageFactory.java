package com.rdm.coffeejava.decorator;

import com.rdm.coffeejava.model.CoffeeConfig;
import com.rdm.coffeejava.model.Extra;

/**
 * <b>Factory</b>: Bir {@link CoffeeConfig} seçimini decorator zincirine çevirir.
 * UI katmanı decorator sınıflarını tek tek tanımak zorunda kalmaz.
 */
public final class BeverageFactory {
    private BeverageFactory() {}

    public static Beverage create(CoffeeConfig c) {
        Beverage b = new BaseBeverage(c.item());
        b = new SizeDecorator(b, c.size());
        b = new MilkDecorator(b, c.milk());
        b = new ShotDecorator(b, c.shots(), c.item().defaultShots());
        for (var e : c.syrups().entrySet()) {
            if (e.getValue() > 0) b = new SyrupDecorator(b, e.getKey(), e.getValue());
        }
        b = new SweetnessDecorator(b, c.sweetness());
        for (Extra extra : c.extras()) b = new ExtraDecorator(b, extra);
        return b;
    }
}
