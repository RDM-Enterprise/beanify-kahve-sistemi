package com.rdm.coffeejava;

import com.rdm.coffeejava.decorator.Beverage;
import com.rdm.coffeejava.decorator.BeverageFactory;
import com.rdm.coffeejava.model.*;
import com.rdm.coffeejava.payment.CardPayment;
import com.rdm.coffeejava.payment.CashPayment;
import com.rdm.coffeejava.service.*;
import com.rdm.coffeejava.ui.Icons;
import com.rdm.coffeejava.ui.ImageAssets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CoffeeJavaTest {

    @BeforeEach
    void clearCart() {
        Cart.get().clear();
    }

    @Test
    void decoratorCalculatesPriceCaloriesAndTags() {
        MenuItem latte = MenuRepository.byId("latte"); // base 120 TL, 150 kcal, 1 shot, WHOLE milk
        CoffeeConfig config = CoffeeConfig.of(latte)
                .size(Size.LARGE)              // +25 TL, +80 kcal
                .milk(MilkType.OAT)            // +10 TL, +50 kcal
                .shots(2)                      // +12 TL, +5 kcal (+1 ekstra shot)
                .syrup(Syrup.CARAMEL, 2)       // +16 TL, +50 kcal
                .sweetness(Sweetness.HIGH)     // +0 TL,  +35 kcal
                .extra(Extra.CREAM, true)      // +10 TL, +50 kcal
                .extra(Extra.CINNAMON, true)   // +0 TL,  +3 kcal
                .build();

        Beverage beverage = BeverageFactory.create(config);
        assertEquals(193.0, beverage.price(), 0.001);
        assertEquals(423, beverage.calories());
        assertTrue(beverage.tags().containsAll(List.of(
                "Büyük Boy", "Yulaf Sütü", "+1 Shot", "Karamel x2", "Çok Tatlı", "Krema", "Tarçın")));
    }

    @Test
    void builderAndToBuilderProduceEqualOrModifiedImmutableConfigs() {
        MenuItem cap = MenuRepository.byId("cappuccino");
        CoffeeConfig c1 = CoffeeConfig.of(cap).milk(MilkType.ALMOND).syrup(Syrup.VANILLA, 1).build();
        CoffeeConfig c2 = c1.toBuilder().build();
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());

        CoffeeConfig c3 = c1.toBuilder().size(Size.SMALL).build();
        assertNotEquals(c1, c3);
        assertEquals(Size.MEDIUM, c1.size());
        assertEquals(Size.SMALL, c3.size());
    }

    @Test
    void cartMergesIdenticalConfigsAndAppliesDiscounts() {
        AtomicInteger events = new AtomicInteger();
        Cart.get().addListener(events::incrementAndGet);

        CoffeeConfig cfg = CoffeeConfig.defaultFor(MenuRepository.byId("americano")); // 100 base + 15 medium = 115
        Cart.get().add(cfg, 1);
        Cart.get().add(cfg, 2);

        assertEquals(1, Cart.get().items().size());
        assertEquals(3, Cart.get().count());
        assertEquals(300.0, Cart.get().baseTotal(), 0.001);
        assertEquals(45.0, Cart.get().extrasTotal(), 0.001);
        assertEquals(345.0, Cart.get().subtotal(), 0.001);

        Discount d = DiscountService.find("hosgeldin25").orElseThrow();
        Cart.get().applyDiscount(d);
        assertEquals(25.0, Cart.get().discountAmount(), 0.001);
        assertEquals(320.0, Cart.get().total(), 0.001);
        assertTrue(events.get() >= 3);
    }

    @Test
    void paymentStrategiesValidateCardAndCash() {
        assertTrue(CardPayment.isValid("4242 4242 4242 4242"));
        assertFalse(CardPayment.isValid("4242 4242 4242 4243"));
        assertFalse(new CardPayment("1234").pay(100).success());
        assertTrue(new CardPayment("4242424242424242").pay(100).success());
        assertTrue(new CashPayment().pay(100).success());
    }

    @Test
    void orderStatusTransitionsFollowStateLifecycle() {
        CoffeeConfig cfg = CoffeeConfig.defaultFor(MenuRepository.byId("espresso"));
        Order order = OrderService.get().place(List.of(new CartItem(cfg, 1)), 105, "Nakit (Kasada)");

        assertEquals(OrderStatus.RECEIVED, order.status());
        OrderService.get().advance(order);
        assertEquals(OrderStatus.PREPARING, order.status());
        OrderService.get().advance(order);
        assertEquals(OrderStatus.READY, order.status());
        OrderService.get().advance(order);
        assertEquals(OrderStatus.DELIVERED, order.status());
        assertTrue(order.status().isFinal());
    }

    @Test
    void allCoffeePhotosBrandAssetsAndIconsExistInResources() {
        assertNotNull(ImageAssets.load("brand/logo.png"), "brand/logo.png bulunamadı");
        assertNotNull(ImageAssets.load("brand/avatar.png"), "brand/avatar.png bulunamadı");
        assertNotNull(ImageAssets.load("coffees/default.jpg"), "coffees/default.jpg bulunamadı");

        for (MenuItem item : MenuRepository.all()) {
            assertNotNull(ImageAssets.load("coffees/" + item.image()),
                    item.id() + " ürününün görsel dosyası eksik: " + item.image());
        }
        for (Icons.Type type : Icons.Type.values()) {
            assertNotNull(ImageAssets.load("icons/" + type.fileName()),
                    "İkon dosyası eksik: " + type.fileName());
        }
    }

    @Test
    void authServicePersistsRegistrationLoginAndPointsInJson(@TempDir Path tempDir) throws Exception {
        Path jsonFile = tempDir.resolve("data").resolve("users.json");
        AuthService auth = new AuthService(new UserRepository(jsonFile));

        // Varsayılan demo kullanıcılarla JSON dosyası oluşmalı
        assertTrue(Files.isRegularFile(jsonFile));
        assertTrue(auth.login("sabri@coffeejava.app", "123456", true).success());
        assertFalse(auth.login("sabri@coffeejava.app", "yanlis", true).success());
        auth.logout();
        assertFalse(auth.isLoggedIn());

        // Yeni kullanıcı kaydı ve validasyonlar
        assertFalse(auth.register("Zeynep Kaya", "sabri@coffeejava.app", "05001112233",
                "secret123", "secret123", AppSettings.BRANCHES.get(0)).success());
        assertFalse(auth.register("Zeynep Kaya", "zeynep@ornek.com", "05001112233",
                "123", "123", AppSettings.BRANCHES.get(0)).success());
        assertFalse(auth.register("Zeynep Kaya", "zeynep@ornek.com", "05001112233",
                "secret123", "farkli123", AppSettings.BRANCHES.get(0)).success());

        AuthResult reg = auth.register("Zeynep Kaya", "zeynep@ornek.com", "0500 111 22 33",
                "secret123", "secret123", "Kadıköy Moda Şubesi");
        assertTrue(reg.success());
        assertEquals(User.WELCOME_POINTS, auth.currentUser().points());

        // Puan ekleme ve profil güncelleme JSON'a kaydedilmeli
        auth.addPointsToCurrentUser(45);
        assertTrue(auth.updateProfile("Zeynep Kaya Yılmaz", "0500 999 88 77", "Beşiktaş Çarşı Şubesi", "").success());

        String rawJson = Files.readString(jsonFile);
        assertTrue(rawJson.contains("zeynep@ornek.com"));
        assertTrue(rawJson.contains("Zeynep Kaya Yılmaz"));
        assertFalse(rawJson.contains("secret123")); // düz metin parola yazılmamalı

        // Yeni bir UserRepository örneğiyle diskten geri okuma
        AuthService reloaded = new AuthService(new UserRepository(jsonFile));
        AuthResult loginAgain = reloaded.login("zeynep@ornek.com", "secret123", true);
        assertTrue(loginAgain.success());
        assertEquals("Zeynep Kaya Yılmaz", reloaded.currentUser().name());
        assertEquals(User.WELCOME_POINTS + 45, reloaded.currentUser().points());
        assertEquals("Beşiktaş Çarşı Şubesi", reloaded.currentUser().favoriteBranch());
    }

    @Test
    void onlyBsrPrefixedUsersCanAccessBaristaPanel(@TempDir Path tempDir) {
        Path jsonFile = tempDir.resolve("data").resolve("users.json");
        AuthService auth = new AuthService(new UserRepository(jsonFile));

        // USR-1001 müşteri erişememeli
        AuthResult customerLogin = auth.login("sabri@coffeejava.app", "123456", false);
        assertTrue(customerLogin.success());
        assertEquals("USR-1001", customerLogin.user().id());
        assertFalse(customerLogin.user().canAccessBaristaPanel());

        // BSR-1001 barista erişebilmeli
        AuthResult baristaLogin = auth.login("barista@coffeejava.app", "123456", false);
        assertTrue(baristaLogin.success());
        assertEquals("BSR-1001", baristaLogin.user().id());
        assertTrue(baristaLogin.user().canAccessBaristaPanel());

        // Yeni kayıt olan kullanıcı USR-1002 kodu alır ve barista paneline erişemez
        AuthResult newReg = auth.register("Ali Demir", "ali@ornek.com", "0500 222 33 44",
                "secret123", "secret123", AppSettings.BRANCHES.get(0));
        assertTrue(newReg.success());
        assertEquals("USR-1002", newReg.user().id());
        assertFalse(newReg.user().canAccessBaristaPanel());

        // Rolü BARISTA olsa bile kodu USR olan kullanıcı erişememeli; kodu BSR olan erişebilmeli
        User usrWithBaristaRole = new User("USR-9999", "Test", "t1@ornek.com", "", "", UserRole.BARISTA, 0, "", "", "");
        User bsrUser = new User("BSR-2002", "Test Barista", "t2@ornek.com", "", "", UserRole.CUSTOMER, 0, "", "", "");
        assertFalse(usrWithBaristaRole.canAccessBaristaPanel());
        assertTrue(bsrUser.canAccessBaristaPanel());
    }

    @Test
    void orderHistoryIsPerUserAndPersistsInJsonAcrossRestarts(@TempDir Path tempDir) throws Exception {
        Path usersJson = tempDir.resolve("data").resolve("users.json");
        Path ordersJson = tempDir.resolve("data").resolve("orders.json");

        AuthService auth = new AuthService(new UserRepository(usersJson));
        OrderRepository orderRepo = new OrderRepository(ordersJson);
        OrderService orders = new OrderService(orderRepo, auth::currentUser);

        // 1) Sabri (USR-1001) giriş yapıp özelleştirilmiş sipariş verir
        User sabri = auth.login("sabri@coffeejava.app", "123456", false).user();
        CoffeeConfig sabriCoffee = CoffeeConfig.of(MenuRepository.byId("mocha"))
                .size(Size.LARGE)
                .milk(MilkType.ALMOND)
                .syrup(Syrup.HAZELNUT, 2)
                .extra(Extra.CREAM, true)
                .build();
        Order sabriPlaced = orders.place(List.of(new CartItem(sabriCoffee, 2)), 390.0, "Kredi / Banka Kartı");
        orders.advance(sabriPlaced); // PREPARING olarak diske kaydedilmeli

        // 2) Yeni kayıt olan kullanıcı (USR-1002) başka kimsenin siparişini görmemeli
        User yeni = auth.register("Merve Yıldız", "merve@ornek.com", "0500 333 44 55",
                "secret123", "secret123", "Kadıköy Moda Şubesi").user();
        orderRepo.ensureUser(yeni.id());
        assertTrue(orders.customerOrders().isEmpty(), "Yeni kullanıcının geçmişi boş olmalı");

        CoffeeConfig merveCoffee = CoffeeConfig.defaultFor(MenuRepository.byId("cappuccino"));
        Order mervePlaced = orders.place(List.of(new CartItem(merveCoffee, 1)), 135.0, "Nakit (Kasada)");
        orders.advance(mervePlaced);
        orders.advance(mervePlaced);
        orders.advance(mervePlaced); // DELIVERED

        // 3) Uygulama kapatılıp yeniden açılmış gibi diskten sıfırdan yükle
        AuthService restartedAuth = new AuthService(new UserRepository(usersJson));
        OrderService restartedOrders = new OrderService(new OrderRepository(ordersJson), restartedAuth::currentUser);

        restartedAuth.login("sabri@coffeejava.app", "123456", false);
        List<Order> sabriHistory = restartedOrders.customerOrders();
        assertTrue(sabriHistory.stream().allMatch(o -> "USR-1001".equals(o.userId())));
        Order reloadedSabriOrder = sabriHistory.stream()
                .filter(o -> o.number() == sabriPlaced.number())
                .findFirst().orElseThrow();
        assertEquals(OrderStatus.PREPARING, reloadedSabriOrder.status());
        assertEquals(2, reloadedSabriOrder.items().get(0).quantity());
        assertEquals(Size.LARGE, reloadedSabriOrder.items().get(0).config().size());
        assertEquals(MilkType.ALMOND, reloadedSabriOrder.items().get(0).config().milk());
        assertEquals(2, reloadedSabriOrder.items().get(0).config().pumps(Syrup.HAZELNUT));
        assertTrue(reloadedSabriOrder.items().get(0).config().extras().contains(Extra.CREAM));

        restartedAuth.login("merve@ornek.com", "secret123", false);
        List<Order> merveHistory = restartedOrders.customerOrders();
        assertEquals(1, merveHistory.size());
        assertEquals("USR-1002", merveHistory.get(0).userId());
        assertEquals(OrderStatus.DELIVERED, merveHistory.get(0).status());

        restartedAuth.login("barista@coffeejava.app", "123456", false);
        List<Order> basriHistory = restartedOrders.customerOrders();
        assertTrue(basriHistory.stream().allMatch(o -> "BSR-1001".equals(o.userId())));
        assertFalse(basriHistory.stream().anyMatch(o -> o.number() == sabriPlaced.number()));
    }

    @Test
    void freeCoffeeRewardAppliesInCartAndDeductsThousandPoints(@TempDir Path tempDir) {
        Path usersJson = tempDir.resolve("data").resolve("users.json");
        AuthService auth = new AuthService(new UserRepository(usersJson));
        auth.login("sabri@coffeejava.app", "123456", false); // başlangıç 750 puan
        assertFalse(auth.currentUser().canRedeemFreeCoffee());
        assertFalse(auth.spendPointsFromCurrentUser(User.REWARD_THRESHOLD));

        // 300 puan daha kazanınca 1050 puana ulaşır ve ücretsiz kahve hakkı açılır
        auth.addPointsToCurrentUser(300);
        assertEquals(1050, auth.currentUser().points());
        assertTrue(auth.currentUser().canRedeemFreeCoffee());
        assertEquals(1, auth.currentUser().availableFreeCoffees());

        // Tek kahvelik sepette ücretsiz kahve ödülü tutarı 0 TL yapar
        CoffeeConfig latte = CoffeeConfig.defaultFor(MenuRepository.byId("latte")); // 135 TL
        Cart.get().add(latte, 1);
        Cart.get().setUseFreeCoffeeReward(true);
        assertEquals(135.0, Cart.get().freeCoffeeDiscountAmount(), 0.001);
        assertEquals(0.0, Cart.get().total(), 0.001);

        // İkinci bir kahve eklendiğinde yalnızca 1 kahve ücretsiz olur
        CoffeeConfig americano = CoffeeConfig.defaultFor(MenuRepository.byId("americano")); // 115 TL
        Cart.get().add(americano, 1);
        assertEquals(135.0, Cart.get().freeCoffeeDiscountAmount(), 0.001);
        assertEquals(115.0, Cart.get().total(), 0.001);

        // Sipariş onaylandığında 1000 puan düşer ve JSON'a kalıcı yazılır
        assertTrue(auth.spendPointsFromCurrentUser(User.REWARD_THRESHOLD));
        assertEquals(50, auth.currentUser().points());
        assertFalse(auth.currentUser().canRedeemFreeCoffee());

        AuthService reloaded = new AuthService(new UserRepository(usersJson));
        reloaded.login("sabri@coffeejava.app", "123456", false);
        assertEquals(50, reloaded.currentUser().points());
    }

    @Test
    void deleteCurrentAccountRemovesUserAndOrdersFromJson(@TempDir Path tempDir) {
        Path usersJson = tempDir.resolve("data").resolve("users.json");
        Path ordersJson = tempDir.resolve("data").resolve("orders.json");

        AuthService auth = new AuthService(new UserRepository(usersJson));
        OrderService orders = new OrderService(new OrderRepository(ordersJson), auth::currentUser);

        User user = auth.register("Caner Aydın", "caner@ornek.com", "0500 444 55 66",
                "secret123", "secret123", AppSettings.BRANCHES.get(0)).user();
        orders.place(List.of(new CartItem(CoffeeConfig.defaultFor(MenuRepository.byId("espresso")), 1)),
                105.0, "Nakit (Kasada)");
        assertEquals(1, orders.ordersForUser(user).size());

        orders.removeOrdersForUser(user);
        AuthResult del = auth.deleteCurrentAccount();
        assertTrue(del.success());
        assertFalse(auth.isLoggedIn());
        assertTrue(orders.ordersForUser(user).isEmpty());

        // Yeniden yüklendiğinde kullanıcı ve siparişleri kalıcı olarak silinmiş olmalı
        AuthService reloadedAuth = new AuthService(new UserRepository(usersJson));
        OrderService reloadedOrders = new OrderService(new OrderRepository(ordersJson), reloadedAuth::currentUser);
        assertFalse(reloadedAuth.login("caner@ornek.com", "secret123", false).success());
        assertTrue(reloadedOrders.ordersForUser(user).isEmpty());
    }

    @Test
    void trackedOrderPrioritizesActiveOrdersForCustomerAndBaristaAndSyncsAcrossInstances(@TempDir Path tempDir) throws Exception {
        Path usersJson = tempDir.resolve("data").resolve("users.json");
        Path ordersJson = tempDir.resolve("data").resolve("orders.json");

        AuthService auth = new AuthService(new UserRepository(usersJson));
        OrderService orders = new OrderService(new OrderRepository(ordersJson), auth::currentUser);

        // Müşteri (USR-1001) arka arkaya 3 sipariş verir; sonuncusu (#3) teslim edilse bile aktif olanlar üstte görünmeli
        auth.login("sabri@coffeejava.app", "123456", false);
        CoffeeConfig cfg = CoffeeConfig.defaultFor(MenuRepository.byId("latte"));
        Order o1 = orders.place(List.of(new CartItem(cfg, 1)), 135.0, "Kredi / Banka Kartı");
        Order o2 = orders.place(List.of(new CartItem(cfg, 1)), 135.0, "Nakit (Kasada)");
        Order o3 = orders.place(List.of(new CartItem(cfg, 1)), 0.0, "Ücretsiz Kahve (1000 ★)");

        // o3 tamamen teslim edildi, o2 READY, o1 RECEIVED
        orders.advance(o3);
        orders.advance(o3);
        orders.advance(o3); // DELIVERED
        orders.advance(o2);
        orders.advance(o2); // READY

        // Müşteri ekranında teslim edilmiş o3'te takılı kalmamalı, aktif olan o2 görünmeli
        assertEquals(o2.number(), orders.trackedOrder(null).orElseThrow().number());

        // o1 ilerletildiğinde (PREPARING) son güncellenen aktif sipariş o1 üstte görünmeli
        orders.advance(o1);
        assertEquals(o1.number(), orders.trackedOrder(null).orElseThrow().number());

        // Barista (BSR-1001) giriş yaptığında eski #1046 seed siparişinde takılı kalmayıp aktif kuyruk siparişini görmeli
        auth.login("barista@coffeejava.app", "123456", false);
        Order baristaTracked = orders.trackedOrder(null).orElseThrow();
        assertFalse(baristaTracked.status().isFinal());
        assertEquals(o1.number(), baristaTracked.number());

        // İkinci bir pencere/örnek üzerinden sipariş durumu değiştirildiğinde syncFromDisk ile anlık güncellenmeli
        AuthService customerWindowAuth = new AuthService(new UserRepository(usersJson));
        customerWindowAuth.login("sabri@coffeejava.app", "123456", false);
        OrderService customerWindowOrders = new OrderService(new OrderRepository(ordersJson), customerWindowAuth::currentUser);

        Thread.sleep(20); // dosya mtime farkı için
        orders.advance(o1); // Barista penceresinde PREPARING -> READY yapıldı ve diske yazıldı
        Files.setLastModifiedTime(ordersJson, java.nio.file.attribute.FileTime.fromMillis(System.currentTimeMillis() + 2000));

        assertTrue(customerWindowOrders.syncFromDisk());
        Order synced = customerWindowOrders.trackedOrder(o1.number()).orElseThrow();
        assertEquals(OrderStatus.READY, synced.status());
    }
}
