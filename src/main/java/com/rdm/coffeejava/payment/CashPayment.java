package com.rdm.coffeejava.payment;

import com.rdm.coffeejava.ui.Theme;

public final class CashPayment implements PaymentMethod {
    @Override public String name() { return "Nakit (Kasada)"; }

    @Override
    public PaymentResult pay(double amount) {
        return new PaymentResult(true, "Ödemenizi kasada " + Theme.money(amount) + " olarak yapabilirsiniz.");
    }
}
