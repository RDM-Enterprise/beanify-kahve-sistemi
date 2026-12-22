package com.rdm.coffeejava.payment;

import com.rdm.coffeejava.ui.Theme;

public final class CoffeeJavaPayPayment implements PaymentMethod {
    @Override public String name() { return "Coffee Java Pay / QR"; }

    @Override
    public PaymentResult pay(double amount) {
        return new PaymentResult(true, "Coffee Java Pay ile " + Theme.money(amount) + " ödendi. 2 kat puan kazandınız!");
    }

    @Override public int pointMultiplier() { return 2; }
}
