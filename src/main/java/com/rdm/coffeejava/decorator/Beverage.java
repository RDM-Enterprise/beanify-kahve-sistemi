package com.rdm.coffeejava.decorator;

import java.util.List;

/**
 * <b>Decorator deseni</b> – bileşen arayüzü. Temel kahve ve üzerine eklenen her
 * özelleştirme (boy, süt, shot, şurup, ekstra) bu arayüzü uygular.
 */
public interface Beverage {
    String name();
    double price();
    int calories();
    /** Sepette görünen kısa etiketler: "Orta Boy", "Yulaf Sütü", "+1 Shot"... */
    List<String> tags();
}
