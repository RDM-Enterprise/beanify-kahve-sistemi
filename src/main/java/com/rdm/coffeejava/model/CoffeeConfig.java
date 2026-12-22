package com.rdm.coffeejava.model;

import java.util.*;

/**
 * Bir kahvenin tüm özelleştirme seçimlerini tutan değiştirilemez (immutable) nesne.
 * <p>
 * <b>Builder deseni</b>: Çok sayıda opsiyonel parametre olduğu için nesne
 * {@link Builder} ile adım adım kurulur. {@link #toBuilder()} ile mevcut bir
 * seçim düzenlenmek üzere tekrar builder'a çevrilebilir (Sepette "Düzenle").
 */
public final class CoffeeConfig {

    private final MenuItem item;
    private final Size size;
    private final MilkType milk;
    private final int shots;
    private final Map<Syrup, Integer> syrups;
    private final Sweetness sweetness;
    private final Set<Extra> extras;

    private CoffeeConfig(Builder b) {
        this.item = b.item;
        this.size = b.size;
        this.milk = b.milk;
        this.shots = b.shots;
        EnumMap<Syrup, Integer> s = new EnumMap<>(Syrup.class);
        b.syrups.forEach((k, v) -> { if (v > 0) s.put(k, v); });
        this.syrups = Collections.unmodifiableMap(s);
        this.sweetness = b.sweetness;
        this.extras = Collections.unmodifiableSet(b.extras.isEmpty()
                ? EnumSet.noneOf(Extra.class) : EnumSet.copyOf(b.extras));
    }

    public static Builder of(MenuItem item) { return new Builder(item); }

    public static CoffeeConfig defaultFor(MenuItem item) { return of(item).build(); }

    public Builder toBuilder() {
        Builder b = new Builder(item);
        b.size = size;
        b.milk = milk;
        b.shots = shots;
        b.syrups.putAll(syrups);
        b.sweetness = sweetness;
        b.extras.addAll(extras);
        return b;
    }

    public MenuItem item() { return item; }
    public Size size() { return size; }
    public MilkType milk() { return milk; }
    public int shots() { return shots; }
    public Map<Syrup, Integer> syrups() { return syrups; }
    public int pumps(Syrup s) { return syrups.getOrDefault(s, 0); }
    public int totalSyrupPumps() { return syrups.values().stream().mapToInt(Integer::intValue).sum(); }
    public Sweetness sweetness() { return sweetness; }
    public Set<Extra> extras() { return extras; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CoffeeConfig c)) return false;
        return shots == c.shots && item.id().equals(c.item.id()) && size == c.size && milk == c.milk
                && syrups.equals(c.syrups) && sweetness == c.sweetness && extras.equals(c.extras);
    }

    @Override
    public int hashCode() {
        return Objects.hash(item.id(), size, milk, shots, syrups, sweetness, extras);
    }

    /** Adım adım kahve kurulumu. */
    public static final class Builder {
        public static final int MIN_SHOTS = 1;
        public static final int MAX_SHOTS = 4;

        private final MenuItem item;
        private Size size = Size.MEDIUM;
        private MilkType milk;
        private int shots;
        private final EnumMap<Syrup, Integer> syrups = new EnumMap<>(Syrup.class);
        private Sweetness sweetness = Sweetness.MEDIUM;
        private final EnumSet<Extra> extras = EnumSet.noneOf(Extra.class);

        private Builder(MenuItem item) {
            this.item = Objects.requireNonNull(item);
            this.milk = item.defaultMilk();
            this.shots = item.defaultShots();
        }

        public Builder size(Size s) { this.size = s; return this; }
        public Builder milk(MilkType m) { this.milk = m; return this; }
        public Builder shots(int n) { this.shots = Math.max(MIN_SHOTS, Math.min(MAX_SHOTS, n)); return this; }
        public Builder syrup(Syrup s, int pumps) {
            syrups.put(s, Math.max(0, Math.min(Syrup.MAX_PUMPS, pumps)));
            return this;
        }
        public Builder sweetness(Sweetness s) { this.sweetness = s; return this; }
        public Builder extra(Extra e, boolean on) {
            if (on) extras.add(e); else extras.remove(e);
            return this;
        }

        public MenuItem item() { return item; }
        public Size size() { return size; }
        public MilkType milk() { return milk; }
        public int shots() { return shots; }
        public int pumps(Syrup s) { return syrups.getOrDefault(s, 0); }
        public Sweetness sweetness() { return sweetness; }
        public boolean hasExtra(Extra e) { return extras.contains(e); }

        public CoffeeConfig build() { return new CoffeeConfig(this); }
    }
}
