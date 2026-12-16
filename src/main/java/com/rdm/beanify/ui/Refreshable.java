package com.rdm.beanify.ui;

/** Sayfa gösterilmeden önce verisini yenilemek isteyen sayfalar. */
public interface Refreshable {
    void onShow();
}
