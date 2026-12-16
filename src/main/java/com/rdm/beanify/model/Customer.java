package com.rdm.beanify.model;

/** Oturum açmış kullanıcı (demo için tek kullanıcı). */
public final class Customer {
    private static final Customer CURRENT = new Customer("Sabri Yılmaz", "sabri@beanify.app", 750);

    public static final int REWARD_THRESHOLD = 1000;

    private final String name;
    private final String email;
    private int points;

    private Customer(String name, String email, int points) {
        this.name = name;
        this.email = email;
        this.points = points;
    }

    public static Customer current() { return CURRENT; }

    public String name() { return name; }
    public String email() { return email; }
    public int points() { return points; }
    public void addPoints(int p) { points += p; }

    public String initials() {
        String[] parts = name.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) if (!p.isEmpty()) sb.append(p.charAt(0));
        return sb.toString().toUpperCase();
    }
}
