package com.rdm.coffeejava.service;

/** İndirim stratejisi. */
public interface Discount {
    Discount NONE = new Discount() {
        @Override public String code() { return ""; }
        @Override public String description() { return "İndirim yok"; }
        @Override public double amountFor(double subtotal) { return 0; }
    };

    String code();
    String description();
    double amountFor(double subtotal);

    static Discount percent(String code, int percent) {
        return new Discount() {
            @Override public String code() { return code; }
            @Override public String description() { return "%" + percent + " indirim"; }
            @Override public double amountFor(double subtotal) { return Math.round(subtotal * percent) / 100.0; }
        };
    }

    static Discount fixed(String code, double amount, double minSubtotal) {
        return new Discount() {
            @Override public String code() { return code; }
            @Override public String description() { return (int) amount + " TL indirim (min. " + (int) minSubtotal + " TL)"; }
            @Override public double amountFor(double subtotal) { return subtotal >= minSubtotal ? Math.min(amount, subtotal) : 0; }
        };
    }
}
