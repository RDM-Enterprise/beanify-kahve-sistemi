package com.rdm.coffeejava.service;

import com.rdm.coffeejava.model.Category;
import com.rdm.coffeejava.model.MenuItem;
import com.rdm.coffeejava.model.MilkType;

import java.util.List;
import java.util.Locale;

import static com.rdm.coffeejava.model.Category.*;
import static com.rdm.coffeejava.model.MilkType.*;

/**
 * Menü verisi. Her ürünün görseli {@code src/main/resources/images/coffees/} klasöründeki
 * PNG veya JPG dosyasından okunur; yeni ürün eklerken görsel dosyasını bu klasöre koymanız yeterlidir.
 */
public final class MenuRepository {
    private static final List<MenuItem> ITEMS = List.of(
        new MenuItem("espresso", "Espresso", ESPRESSO, 90, 5, "espresso.jpg", false, NONE, 1, "Yoğun ve kremalı tek shot"),
        new MenuItem("americano", "Americano", ESPRESSO, 100, 15, "americano.jpg", false, NONE, 2, "Sıcak su ile yumuşatılmış espresso"),
        new MenuItem("latte", "Latte", LATTE, 120, 150, "latte.jpg", false, WHOLE, 1, "Espresso ve bol buharlı süt"),
        new MenuItem("cappuccino", "Cappuccino", LATTE, 120, 130, "cappuccino.jpg", false, WHOLE, 2, "Eşit oranda espresso, süt ve köpük"),
        new MenuItem("flatwhite", "Flat White", LATTE, 125, 120, "flatwhite.jpg", false, WHOLE, 2, "Kadifemsi mikro köpük, çift shot"),
        new MenuItem("mocha", "Mocha", LATTE, 135, 260, "mocha.jpg", false, WHOLE, 2, "Espresso, çikolata ve süt"),
        new MenuItem("caramel_macchiato", "Caramel Macchiato", LATTE, 140, 240, "caramel_macchiato.jpg", false, WHOLE, 1, "Vanilya, süt ve karamel sos"),
        new MenuItem("iced_americano", "Iced Americano", COLD, 110, 15, "iced_americano.jpg", true, NONE, 2, "Buz üzerinde espresso"),
        new MenuItem("iced_latte", "Iced Latte", COLD, 130, 140, "iced_latte.jpg", true, WHOLE, 1, "Soğuk süt ve espresso"),
        new MenuItem("iced_caramel", "Iced Caramel Latte", COLD, 145, 220, "iced_caramel.jpg", true, WHOLE, 1, "Karamelli buzlu latte"),
        new MenuItem("cold_brew", "Cold Brew", COLD, 120, 10, "cold_brew.jpg", true, NONE, 2, "18 saat soğuk demleme"),
        new MenuItem("matcha_latte", "Matcha Latte", SPECIAL, 140, 160, "matcha_latte.jpg", true, OAT, 1, "Japon matcha ve yulaf sütü"),
        new MenuItem("pumpkin", "Pumpkin Spice Latte", SPECIAL, 150, 280, "pumpkin.jpg", false, WHOLE, 1, "Balkabağı baharatlı sezon klasiği"),
        new MenuItem("coffee_java_special", "Coffee Java Special", SPECIAL, 155, 210, "coffee_java_special.jpg", false, OAT, 2, "Fındık, tarçın ve yulaf sütüyle imza tarif")
    );

    private MenuRepository() {}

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
