package com.rdm.coffeejava.model;

/**
 * Siparişin yaşam döngüsü. <b>State deseni</b>nin enum ile sade bir uygulaması:
 * her durum kendinden sonraki durumu ve barista butonunun metnini bilir.
 */
public enum OrderStatus {
    RECEIVED("Sipariş Alındı", "Bekliyor", "Hazırlamaya Başla") {
        @Override public OrderStatus next() { return PREPARING; }
    },
    PREPARING("Hazırlanıyor", "Hazırlanıyor", "Hazır / Tamamla") {
        @Override public OrderStatus next() { return READY; }
    },
    READY("Hazır Bekliyor", "Hazır", "Teslim Et") {
        @Override public OrderStatus next() { return DELIVERED; }
    },
    DELIVERED("Teslim Edildi", "Teslim Edildi", "") {
        @Override public OrderStatus next() { return this; }
    };

    private final String label;
    private final String shortLabel;
    private final String actionLabel;

    OrderStatus(String label, String shortLabel, String actionLabel) {
        this.label = label;
        this.shortLabel = shortLabel;
        this.actionLabel = actionLabel;
    }

    public abstract OrderStatus next();

    public boolean isFinal() { return this == DELIVERED; }
    public String label() { return label; }
    public String shortLabel() { return shortLabel; }
    public String actionLabel() { return actionLabel; }
}
