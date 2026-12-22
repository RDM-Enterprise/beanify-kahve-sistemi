package com.rdm.coffeejava.payment;

/**
 * <b>Strategy deseni</b>: Ödeme yöntemi çalışma anında seçilir; ödeme ekranı
 * hangi somut yöntemle çalıştığını bilmez.
 */
public interface PaymentMethod {
    String name();
    PaymentResult pay(double amount);
    /** Sadakat puanı çarpanı. */
    default int pointMultiplier() { return 1; }
}
