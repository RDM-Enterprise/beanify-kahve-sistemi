package com.rdm.beanify.ui;

import com.rdm.beanify.model.CartItem;
import com.rdm.beanify.model.MenuItem;

/** Sayfalar arası geçiş ve oturum kapatma arayüzü (MainFrame uygular). */
public interface Navigator {
    enum Page { MENU, CUSTOMIZE, CHECKOUT, TRACKING, PROFILE, BARISTA, SETTINGS }

    void go(Page page);
    void customize(MenuItem item);
    void edit(CartItem item);
    void toast(String title, String message);
    void logout();
}
