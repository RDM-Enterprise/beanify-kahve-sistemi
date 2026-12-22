package com.rdm.coffeejava.ui;

import com.rdm.coffeejava.model.MenuItem;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * {@code src/main/resources/images/} (veya çalışma dizinindeki {@code ./images/}) klasöründen
 * PNG ve JPG görselleri okuyan, önbellekleyen ve yüksek kalitede ölçekleyen yardımcı sınıf.
 * <p>
 * Görsel güncellerken mevcut dosyanın uzantısını {@code .jpg} yerine {@code .png} (veya tersi)
 * yapsanız bile otomatik olarak bulur.
 */
public final class ImageAssets {
    private static final List<String> EXTENSIONS = List.of(".png", ".jpg", ".jpeg");
    private static final Map<String, BufferedImage> RAW_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> MONO_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, BufferedImage> SCALED_CACHE = new ConcurrentHashMap<>();

    private ImageAssets() {}

    /** Önbelleği temizler (çalışma sırasında dosya yenilenirse çağrılabilir). */
    public static void clearCache() {
        RAW_CACHE.clear();
        MONO_CACHE.clear();
        SCALED_CACHE.clear();
    }

    /** {@code images/} altındaki göreli yoldan görsel yükler (örn. {@code "brand/logo.png"}). */
    public static BufferedImage load(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) return null;
        String clean = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;
        if (clean.startsWith("images/")) clean = clean.substring("images/".length());

        BufferedImage cached = RAW_CACHE.get(clean);
        if (cached != null) return cached;

        BufferedImage img = tryReadExact(clean);
        if (img == null) {
            String stem = stripExtension(clean);
            for (String ext : EXTENSIONS) {
                img = tryReadExact(stem + ext);
                if (img != null) break;
            }
        }
        if (img != null) RAW_CACHE.put(clean, img);
        return img;
    }

    /** Menü ürünü için {@code images/coffees/} altındaki görseli bulur; yoksa {@code default.jpg} döner. */
    public static BufferedImage coffee(MenuItem item) {
        if (item == null) return load("coffees/default.jpg");
        if (item.image() != null && !item.image().isBlank()) {
            String path = item.image().contains("/") ? item.image() : "coffees/" + item.image();
            BufferedImage img = load(path);
            if (img != null) return img;
        }
        BufferedImage byId = load("coffees/" + item.id());
        return byId != null ? byId : load("coffees/default.jpg");
    }

    /** Görseli hedef boyuta (cover/merkez kırpma) ve yuvarlak köşeye göre ölçekleyip önbellekler. */
    public static BufferedImage coverRounded(String cacheKey, BufferedImage src, int w, int h, int arc, boolean circle) {
        if (src == null || w <= 0 || h <= 0) return null;
        String key = cacheKey + "@" + w + "x" + h + ":" + arc + ":" + circle;
        return SCALED_CACHE.computeIfAbsent(key, k -> {
            double scale = Math.max((double) w / src.getWidth(), (double) h / src.getHeight());
            int sw = Math.max(1, (int) Math.round(src.getWidth() * scale));
            int sh = Math.max(1, (int) Math.round(src.getHeight() * scale));
            BufferedImage scaled = multiStepScale(src, sw, sh);

            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = out.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape clip = circle
                    ? new Ellipse2D.Float(0, 0, w, h)
                    : new RoundRectangle2D.Float(0, 0, w, h, arc, arc);
            g2.setClip(clip);
            g2.drawImage(scaled, (w - sw) / 2, (h - sh) / 2, null);
            g2.dispose();
            return out;
        });
    }

    /**
     * İkon görselini hedef piksel boyutuna ölçekler.
     * Tek renkli (şablon) PNG ikonları istenen renge boyar; çok renkli özel PNG/JPG ikonların
     * kendi orijinal renklerini korur.
     */
    public static BufferedImage icon(String iconFile, int pixelSize, Color tint) {
        String path = iconFile.contains("/") ? iconFile : "icons/" + iconFile;
        BufferedImage src = load(path);
        if (src == null || pixelSize <= 0) return null;
        boolean mono = MONO_CACHE.computeIfAbsent(path, k -> isMonochromeTemplate(src));
        String colorKey = (tint != null && mono) ? Integer.toHexString(tint.getRGB()) : "orig";
        String key = "icon:" + path + "@" + pixelSize + ":" + colorKey;
        return SCALED_CACHE.computeIfAbsent(key, k -> {
            BufferedImage scaled = multiStepScale(src, pixelSize, pixelSize);
            if (tint == null || !mono) return scaled;
            BufferedImage tinted = new BufferedImage(pixelSize, pixelSize, BufferedImage.TYPE_INT_ARGB);
            int rgb = tint.getRGB() & 0x00FFFFFF;
            for (int y = 0; y < pixelSize; y++) {
                for (int x = 0; x < pixelSize; x++) {
                    int a = (scaled.getRGB(x, y) >>> 24) & 0xFF;
                    if (a > 0) tinted.setRGB(x, y, (a << 24) | rgb);
                }
            }
            return tinted;
        });
    }

    /** Graphics2D üzerindeki HiDPI (Retina 2x vb.) ölçek çarpanını döner. */
    public static double deviceScale(Graphics2D g2) {
        var tx = g2.getTransform();
        double sx = Math.hypot(tx.getScaleX(), tx.getShearY());
        return sx > 0.1 ? sx : 1.0;
    }

    private static boolean isMonochromeTemplate(BufferedImage img) {
        int refR = -1, refG = -1, refB = -1;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int argb = img.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a < 40) continue;
                int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
                if (refR < 0) {
                    refR = r; refG = g; refB = b;
                } else if (Math.abs(r - refR) > 18 || Math.abs(g - refG) > 18 || Math.abs(b - refB) > 18) {
                    return false;
                }
            }
        }
        return refR >= 0;
    }

    private static BufferedImage multiStepScale(BufferedImage src, int targetW, int targetH) {
        BufferedImage cur = src;
        int w = src.getWidth(), h = src.getHeight();
        while (w / 2 >= targetW && h / 2 >= targetH) {
            w = Math.max(targetW, w / 2);
            h = Math.max(targetH, h / 2);
            BufferedImage tmp = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = tmp.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(cur, 0, 0, w, h, null);
            g2.dispose();
            cur = tmp;
        }
        if (w == targetW && h == targetH && cur != src) return cur;
        BufferedImage out = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(cur, 0, 0, targetW, targetH, null);
        g2.dispose();
        return out;
    }

    private static BufferedImage tryReadExact(String rel) {
        for (Path base : List.of(Path.of("images"), Path.of("src", "main", "resources", "images"))) {
            Path p = base.resolve(rel);
            if (Files.isRegularFile(p)) {
                try (InputStream in = Files.newInputStream(p)) {
                    BufferedImage img = ImageIO.read(in);
                    if (img != null) return img;
                } catch (Exception ignored) {}
            }
        }
        try (InputStream in = ImageAssets.class.getResourceAsStream("/images/" + rel)) {
            if (in != null) return ImageIO.read(in);
        } catch (Exception ignored) {}
        return null;
    }

    private static String stripExtension(String path) {
        int slash = path.lastIndexOf('/');
        int dot = path.lastIndexOf('.');
        return dot > slash ? path.substring(0, dot) : path;
    }
}
