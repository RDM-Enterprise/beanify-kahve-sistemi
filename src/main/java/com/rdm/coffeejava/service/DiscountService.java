package com.rdm.coffeejava.service;

import java.util.*;

public final class DiscountService {
    private static final Map<String, Discount> CODES = new LinkedHashMap<>();

    static {
        register(Discount.percent("COFFEEJAVA10", 10));
        register(Discount.percent("OGRENCI15", 15));
        register(Discount.fixed("HOSGELDIN25", 25, 100));
    }

    private DiscountService() {}

    private static void register(Discount d) { CODES.put(d.code(), d); }

    public static Optional<Discount> find(String code) {
        if (code == null) return Optional.empty();
        return Optional.ofNullable(CODES.get(code.trim().toUpperCase(Locale.ROOT)));
    }

    public static Collection<String> codes() { return CODES.keySet(); }
}
