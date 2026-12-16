package com.rdm.beanify.payment;

import com.rdm.beanify.ui.Theme;

public final class BeanifyPayPayment implements PaymentMethod {
    @Override public String name() { return "Beanify Pay / QR"; }

    @Override
    public PaymentResult pay(double amount) {
        return new PaymentResult(true, "Beanify Pay ile " + Theme.money(amount) + " ödendi. 2 kat puan kazandınız!");
    }

    @Override public int pointMultiplier() { return 2; }
}
