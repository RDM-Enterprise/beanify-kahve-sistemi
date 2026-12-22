package com.rdm.coffeejava.payment;

import com.rdm.coffeejava.ui.Theme;

public final class CardPayment implements PaymentMethod {
    private final String cardNumber;

    public CardPayment(String cardNumber) { this.cardNumber = cardNumber.replaceAll("\\D", ""); }

    @Override public String name() { return "Kredi / Banka Kartı"; }

    @Override
    public PaymentResult pay(double amount) {
        if (!isValid(cardNumber)) return new PaymentResult(false, "Kart numarası geçersiz.");
        return new PaymentResult(true, "**** " + cardNumber.substring(cardNumber.length() - 4)
                + " numaralı karttan " + Theme.money(amount) + " tahsil edildi.");
    }

    /** Luhn algoritması ile kart numarası doğrulama. */
    public static boolean isValid(String digits) {
        String d = digits.replaceAll("\\D", "");
        if (d.length() < 13 || d.length() > 19) return false;
        int sum = 0;
        boolean dbl = false;
        for (int i = d.length() - 1; i >= 0; i--) {
            int n = d.charAt(i) - '0';
            if (dbl) { n *= 2; if (n > 9) n -= 9; }
            sum += n;
            dbl = !dbl;
        }
        return sum % 10 == 0;
    }
}
