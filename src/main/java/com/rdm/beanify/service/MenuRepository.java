package com.rdm.beanify.service;

import com.rdm.beanify.model.*;

import java.awt.Color;
import java.util.List;
import java.util.Locale;

import static com.rdm.beanify.model.Category.*;
import static com.rdm.beanify.model.CupStyle.*;
import static com.rdm.beanify.model.MilkType.*;

/** Menü verisi (demo için bellekte). */
public final class MenuRepository {
    private static final List<MenuItem> ITEMS = List.of(
        item("espresso", "Espresso", ESPRESSO, 90, 5, ESPRESSO_CUP, 0x3B2314, 0xA0652E, false, NONE, 1, "Yoğun ve kremalı tek shot"),
        item("americano", "Americano", ESPRESSO, 100, 15, MUG, 0x2E1B10, 0x6B4325, false, NONE, 2, "Sıcak su ile yumuşatılmış espresso"),
        item("latte", "Latte", LATTE, 120, 150, MUG, 0x8A5A35, 0xEAD9C3, true, WHOLE, 1, "Espresso ve bol buharlı süt"),
        item("cappuccino", "Cappuccino", LATTE, 120, 130, MUG, 0x7A4C2A, 0xF3E6D4, true, WHOLE, 2, "Eşit oranda espresso, süt ve köpük"),
        item("flatwhite", "Flat White", LATTE, 125, 120, MUG, 0x6E4426, 0xE3CDB0, true, WHOLE, 2, "Kadifemsi mikro köpük, çift shot"),
        item("mocha", "Mocha", LATTE, 135, 260, MUG, 0x4A2718, 0xC99A6E, true, WHOLE, 2, "Espresso, çikolata ve süt"),
        item("caramel_macchiato", "Caramel Macchiato", LATTE, 140, 240, MUG, 0x9B6A3C, 0xF0D9B5, true, WHOLE, 1, "Vanilya, süt ve karamel sos"),
        item("iced_americano", "Iced Americano", COLD, 110, 15, GLASS, 0x2A170C, 0x5A3A22, false, NONE, 2, "Buz üzerinde espresso"),
        item("iced_latte", "Iced Latte", COLD, 130, 140, GLASS, 0x6B4426, 0xE8D6BE, false, WHOLE, 1, "Soğuk süt ve espresso"),
        item("iced_caramel", "Iced Caramel Latte", COLD, 145, 220, GLASS, 0x8A5528, 0xF1D7AE, false, WHOLE, 1, "Karamelli buzlu latte"),
        item("cold_brew", "Cold Brew", COLD, 120, 10, GLASS, 0x24130A, 0x4E2F1B, false, NONE, 2, "18 saat soğuk demleme"),
        item("matcha_latte", "Matcha Latte", SPECIAL, 140, 160, GLASS, 0x6E9A4C, 0xCFE3B5, false, OAT, 1, "Japon matcha ve yulaf sütü"),
        item("pumpkin", "Pumpkin Spice Latte", SPECIAL, 150, 280, MUG, 0xB0662E, 0xF5DEC0, true, WHOLE, 1, "Balkabağı baharatlı sezon klasiği"),
        item("beanify_special", "Beanify Special", SPECIAL, 155, 210, MUG, 0x5C3420, 0xE9C79A, true, OAT, 2, "Fındık, tarçın ve yulaf sütüyle imza tarif")
    );

    private MenuRepository() {}

    private static MenuItem item(String id, String name, Category cat, double price, int cal, CupStyle cup,
                                 int liquid, int top, boolean art, MilkType milk, int shots, String desc) {
        return new MenuItem(id, name, cat, price, cal, cup, new Color(liquid), new Color(top), art, milk, shots, desc);
    }

    public static List<MenuItem> all() { return ITEMS; }

    public static MenuItem byId(String id) {
        return ITEMS.stream().filter(i -> i.id().equals(id)).findFirst().orElseThrow();
    }

    public static List<MenuItem> filter(Category category, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.of("tr"));
        return ITEMS.stream()
                .filter(i -> category == Category.ALL || i.category() == category)
                .filter(i -> q.isEmpty() || i.name().toLowerCase(Locale.of("tr")).contains(q)
                        || i.description().toLowerCase(Locale.of("tr")).contains(q))
                .toList();
    }
}
