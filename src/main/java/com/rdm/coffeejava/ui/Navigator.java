package com.rdm.coffeejava.ui;

import com.rdm.coffeejava.model.CartItem;
import com.rdm.coffeejava.model.MenuItem;

/** Sayfalar arası geçiş ve oturum kapatma arayüzü (MainFrame uygular). */
public interface Navigator {
    enum Page { MENU, CUSTOMIZE, CHECKOUT, TRACKING, PROFILE, BARISTA, SETTINGS }

    void go(Page page);
    void customize(MenuItem item);
    void edit(CartItem item);
    void toast(String title, String message);
    void logout();
}
