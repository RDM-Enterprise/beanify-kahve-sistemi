package com.rdm.coffeejava.model;

/** Kullanıcı rolü. */
public enum UserRole {
    CUSTOMER("Müşteri"),
    BARISTA("Barista");

    private final String label;

    UserRole(String label) { this.label = label; }

    public String label() { return label; }
}
