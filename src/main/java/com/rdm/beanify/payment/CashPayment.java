package com.rdm.beanify.payment;

import com.rdm.beanify.ui.Theme;

public final class CashPayment implements PaymentMethod {
    @Override public String name() { return "Nakit (Kasada)"; }

    @Override
    public PaymentResult pay(double amount) {
        return new PaymentResult(true, "Ödemenizi kasada " + Theme.money(amount) + " olarak yapabilirsiniz.");
    }
}
