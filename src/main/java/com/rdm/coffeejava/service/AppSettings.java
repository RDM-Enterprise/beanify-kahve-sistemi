package com.rdm.coffeejava.service;

import java.util.ArrayList;
import java.util.List;

/** Uygulama ayarları (Singleton + Observer). */
public final class AppSettings {
    public static final List<String> BRANCHES = List.of(
            "Marmara Üniversitesi Şubesi", "Kadıköy Moda Şubesi", "Beşiktaş Çarşı Şubesi", "Maslak Plaza Şubesi");

    private static final AppSettings INSTANCE = new AppSettings();

    private final List<Runnable> listeners = new ArrayList<>();
    private String branch = BRANCHES.get(0);
    private boolean autoBarista = true;
    private int baristaSeconds = 12;
    private boolean notifications = true;

    private AppSettings() {}

    public static AppSettings get() { return INSTANCE; }

    public void addListener(Runnable l) { listeners.add(l); }
    private void fire() { new ArrayList<>(listeners).forEach(Runnable::run); }

    public String branch() { return branch; }
    public void setBranch(String b) { if (!b.equals(branch)) { branch = b; fire(); } }

    public boolean autoBarista() { return autoBarista; }
    public void setAutoBarista(boolean v) { autoBarista = v; fire(); }

    public int baristaSeconds() { return baristaSeconds; }
    public void setBaristaSeconds(int s) { baristaSeconds = s; fire(); }

    public boolean notifications() { return notifications; }
    public void setNotifications(boolean v) { notifications = v; fire(); }
}
