/* Coffee Java — Web Sürümü (GitHub Pages / Tarayıcı Uyumlu) */
(function () {
  "use strict";

  const STORAGE_KEYS = {
    USERS: "coffee_java_users_v1",
    ORDERS: "coffee_java_orders_v1",
    SETTINGS: "coffee_java_settings_v1",
    SESSION: "coffee_java_session_v1"
  };

  const REWARD_THRESHOLD = 1000;
  const WELCOME_POINTS = 100;
  const BARISTA_ID_PREFIX = "BSR";

  const BRANCHES = [
    "Marmara Üniversitesi Şubesi",
    "Kadıköy Moda Şubesi",
    "Beşiktaş Çarşı Şubesi",
    "Maslak Plaza Şubesi"
  ];

  const CATEGORIES = [
    { id: "ALL", label: "Tüm Kahveler" },
    { id: "ESPRESSO", label: "Espresso" },
    { id: "LATTE", label: "Latte" },
    { id: "COLD", label: "Soğuk Kahveler" },
    { id: "SPECIAL", label: "Özel Tarifler" }
  ];

  const SIZES = {
    SMALL:  { id: "SMALL",  code: "S", volume: "250ml", label: "Küçük Boy", priceDelta: 0,  calorieDelta: 0,  cupH: 120 },
    MEDIUM: { id: "MEDIUM", code: "M", volume: "350ml", label: "Orta Boy",  priceDelta: 15, calorieDelta: 40, cupH: 152 },
    LARGE:  { id: "LARGE",  code: "L", volume: "450ml", label: "Büyük Boy", priceDelta: 25, calorieDelta: 80, cupH: 184 }
  };

  const MILKS = {
    WHOLE:        { id: "WHOLE",        label: "Tam Yağlı",  price: 0,  calories: 60, color: "#D9C2A6" },
    OAT:          { id: "OAT",          label: "Yulaf Sütü", price: 10, calories: 50, color: "#CBB08F" },
    ALMOND:       { id: "ALMOND",       label: "Badem Sütü", price: 12, calories: 30, color: "#D2B89B" },
    LACTOSE_FREE: { id: "LACTOSE_FREE", label: "Laktozsuz",  price: 8,  calories: 55, color: "#DFCBB2" },
    NONE:         { id: "NONE",         label: "Sütsüz",     price: 0,  calories: 0,  color: null }
  };

  const SYRUPS = {
    VANILLA:  { id: "VANILLA",  label: "Vanilya Şurubu", shortLabel: "Vanilya", pricePerPump: 8, caloriesPerPump: 20, color: "#E5C17B" },
    CARAMEL:  { id: "CARAMEL",  label: "Karamel Şurubu", shortLabel: "Karamel", pricePerPump: 8, caloriesPerPump: 25, color: "#C77D32" },
    HAZELNUT: { id: "HAZELNUT", label: "Fındık Şurubu",  shortLabel: "Fındık",  pricePerPump: 8, caloriesPerPump: 22, color: "#9C6234" }
  };

  const SWEETNESS = {
    LOW:    { id: "LOW",    label: "Az",   calories: 0 },
    MEDIUM: { id: "MEDIUM", label: "Orta", calories: 15 },
    HIGH:   { id: "HIGH",   label: "Çok",  calories: 35 }
  };

  const EXTRAS = {
    CINNAMON:        { id: "CINNAMON",        label: "Tarçın",        price: 0,  calories: 3 },
    CREAM:           { id: "CREAM",           label: "Krema",         price: 10, calories: 50 },
    CHOCOLATE_SAUCE: { id: "CHOCOLATE_SAUCE", label: "Çikolata Sosu", price: 8,  calories: 40 },
    EXTRA_ICE:       { id: "EXTRA_ICE",       label: "Ekstra Buz",    price: 0,  calories: 0 }
  };

  const DISCOUNTS = {
    COFFEEJAVA10: { code: "COFFEEJAVA10", type: "PERCENT", value: 10, min: 0,   desc: "%10 indirim" },
    OGRENCI15:    { code: "OGRENCI15",    type: "PERCENT", value: 15, min: 0,   desc: "%15 indirim" },
    HOSGELDIN25:  { code: "HOSGELDIN25",  type: "FIXED",   value: 25, min: 100, desc: "25 TL indirim (min. 100 TL)" }
  };

  const ORDER_STATUS = {
    RECEIVED:  { id: "RECEIVED",  order: 0, label: "Sipariş Alındı", shortLabel: "Bekliyor",      actionLabel: "Hazırlamaya Başla", next: "PREPARING" },
    PREPARING: { id: "PREPARING", order: 1, label: "Hazırlanıyor",   shortLabel: "Hazırlanıyor",  actionLabel: "Hazır / Tamamla",   next: "READY" },
    READY:     { id: "READY",     order: 2, label: "Hazır Bekliyor", shortLabel: "Hazır",         actionLabel: "Teslim Et",         next: "DELIVERED" },
    DELIVERED: { id: "DELIVERED", order: 3, label: "Teslim Edildi",  shortLabel: "Teslim Edildi", actionLabel: "",                  next: "DELIVERED" }
  };

  const MENU_ITEMS = [
    { id: "espresso",            name: "Espresso",            category: "ESPRESSO", basePrice: 90,  baseCalories: 5,   image: "espresso.jpg",            cold: false, defaultMilk: "NONE",  defaultShots: 1, description: "Yoğun ve kremalı tek shot" },
    { id: "americano",           name: "Americano",           category: "ESPRESSO", basePrice: 100, baseCalories: 15,  image: "americano.jpg",           cold: false, defaultMilk: "NONE",  defaultShots: 2, description: "Sıcak su ile yumuşatılmış espresso" },
    { id: "latte",               name: "Latte",               category: "LATTE",    basePrice: 120, baseCalories: 150, image: "latte.jpg",               cold: false, defaultMilk: "WHOLE", defaultShots: 1, description: "Espresso ve bol buharlı süt" },
    { id: "cappuccino",          name: "Cappuccino",          category: "LATTE",    basePrice: 120, baseCalories: 130, image: "cappuccino.jpg",          cold: false, defaultMilk: "WHOLE", defaultShots: 2, description: "Eşit oranda espresso, süt ve köpük" },
    { id: "flatwhite",           name: "Flat White",          category: "LATTE",    basePrice: 125, baseCalories: 120, image: "flatwhite.jpg",           cold: false, defaultMilk: "WHOLE", defaultShots: 2, description: "Kadifemsi mikro köpük, çift shot" },
    { id: "mocha",               name: "Mocha",               category: "LATTE",    basePrice: 135, baseCalories: 260, image: "mocha.jpg",               cold: false, defaultMilk: "WHOLE", defaultShots: 2, description: "Espresso, çikolata ve süt" },
    { id: "caramel_macchiato",   name: "Caramel Macchiato",   category: "LATTE",    basePrice: 140, baseCalories: 240, image: "caramel_macchiato.jpg",   cold: false, defaultMilk: "WHOLE", defaultShots: 1, description: "Vanilya, süt ve karamel sos" },
    { id: "iced_americano",      name: "Iced Americano",      category: "COLD",     basePrice: 110, baseCalories: 15,  image: "iced_americano.jpg",      cold: true,  defaultMilk: "NONE",  defaultShots: 2, description: "Buz üzerinde espresso" },
    { id: "iced_latte",          name: "Iced Latte",          category: "COLD",     basePrice: 130, baseCalories: 140, image: "iced_latte.jpg",          cold: true,  defaultMilk: "WHOLE", defaultShots: 1, description: "Soğuk süt ve espresso" },
    { id: "iced_caramel",        name: "Iced Caramel Latte",  category: "COLD",     basePrice: 145, baseCalories: 220, image: "iced_caramel.jpg",        cold: true,  defaultMilk: "WHOLE", defaultShots: 1, description: "Karamelli buzlu latte" },
    { id: "cold_brew",           name: "Cold Brew",           category: "COLD",     basePrice: 120, baseCalories: 10,  image: "cold_brew.jpeg",          cold: true,  defaultMilk: "NONE",  defaultShots: 2, description: "18 saat soğuk demleme" },
    { id: "matcha_latte",        name: "Matcha Latte",        category: "SPECIAL",  basePrice: 140, baseCalories: 160, image: "matcha_latte.jpg",        cold: true,  defaultMilk: "OAT",   defaultShots: 1, description: "Japon matcha ve yulaf sütü" },
    { id: "pumpkin",             name: "Pumpkin Spice Latte", category: "SPECIAL",  basePrice: 150, baseCalories: 280, image: "pumpkin.jpg",             cold: false, defaultMilk: "WHOLE", defaultShots: 1, description: "Balkabağı baharatlı sezon klasiği" },
    { id: "coffee_java_special", name: "Coffee Java Special", category: "SPECIAL",  basePrice: 155, baseCalories: 210, image: "coffee_java_special.jpg", cold: false, defaultMilk: "OAT",   defaultShots: 2, description: "Fındık, tarçın ve yulaf sütüyle imza tarif" }
  ];

  // Varsayılan (seed) JSON verileri — data/users.json & data/orders.json ile birebir aynı
  const DEFAULT_USERS_STORE = {
    lastRememberedEmail: "sabri@coffeejava.app",
    users: [
      {
        id: "USR-1001",
        name: "Sabri Yılmaz",
        email: "sabri@coffeejava.app",
        phone: "0555 123 45 67",
        passwordHash: "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92",
        role: "CUSTOMER",
        points: 750,
        favoriteBranch: "Marmara Üniversitesi Şubesi",
        avatar: "brand/avatar.png",
        createdAt: "2026-12-16 16:36"
      },
      {
        id: "BSR-1001",
        name: "Basri Arın",
        email: "barista@coffeejava.app",
        phone: "0553 791 57 00",
        passwordHash: "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92",
        role: "BARISTA",
        points: 320,
        favoriteBranch: "Marmara Üniversitesi Şubesi",
        avatar: "",
        createdAt: "2026-12-16 16:36"
      }
    ]
  };

  const DEFAULT_ORDERS_STORE = {
    nextOrderNumber: 1047,
    ordersByUser: {
      "USR-1001": [
        {
          number: 1045,
          userId: "USR-1001",
          customerName: "Sabri Yılmaz",
          customerEmail: "sabri@coffeejava.app",
          branch: "Marmara Üniversitesi Şubesi",
          paymentName: "Coffee Java Pay / QR",
          total: 153.0,
          status: "DELIVERED",
          createdAt: "2026-12-22 16:45",
          items: [
            {
              itemId: "latte",
              itemName: "Latte",
              quantity: 1,
              size: "MEDIUM",
              milk: "OAT",
              shots: 1,
              syrups: { VANILLA: 1 },
              sweetness: "MEDIUM",
              extras: []
            }
          ]
        }
      ],
      "BSR-1001": [
        {
          number: 1046,
          userId: "BSR-1001",
          customerName: "Basri Arın",
          customerEmail: "barista@coffeejava.app",
          branch: "Marmara Üniversitesi Şubesi",
          paymentName: "Nakit (Kasada)",
          total: 125.0,
          status: "DELIVERED",
          createdAt: "2026-12-22 17:10",
          items: [
            {
              itemId: "americano",
              itemName: "Americano",
              quantity: 1,
              size: "LARGE",
              milk: "NONE",
              shots: 2,
              syrups: {},
              sweetness: "MEDIUM",
              extras: []
            }
          ]
        }
      ]
    }
  };

  // --- Yardımcılar ---
  function esc(str) {
    return String(str ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function money(v) {
    return "₺" + Number(v || 0).toLocaleString("tr-TR", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  }

  function moneyShort(v) {
    const n = Number(v || 0);
    return Math.round(n) === n
      ? "₺" + n.toLocaleString("tr-TR", { maximumFractionDigits: 0 })
      : money(n);
  }

  function nowTimestamp() {
    const d = new Date();
    const pad = (x) => String(x).padStart(2, "0");
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }

  function displayDate(ts) {
    if (!ts) return "-";
    const m = /^(\d{4})-(\d{2})-(\d{2})\s+(\d{2}:\d{2})/.exec(ts);
    return m ? `${m[3]}.${m[2]}.${m[1]} ${m[4]}` : ts;
  }

  function imgTag(relPath, cls, alt) {
    const primary = `./images/${relPath}`;
    const localFallback = `../src/main/resources/images/${relPath}`;
    const defaultCoffee = `./images/coffees/default.jpg`;
    return `<img src="${esc(primary)}" class="${esc(cls)}" alt="${esc(alt || "")}" onerror="if(!this.dataset.fb){this.dataset.fb='1';this.src='${esc(localFallback)}';}else if(!this.dataset.fb2){this.dataset.fb2='1';this.src='${esc(defaultCoffee)}';}" />`;
  }

  // Saf JS SHA-256 (hem HTTPS github.io hem yerel file:// üzerinde senkron çalışır)
  function sha256(ascii) {
    const bytes = new TextEncoder().encode(ascii);
    const K = [
      0x428a2f98,0x71374491,0xb5c0fbcf,0xe9b5dba5,0x3956c25b,0x59f111f1,0x923f82a4,0xab1c5ed5,
      0xd807aa98,0x12835b01,0x243185be,0x550c7dc3,0x72be5d74,0x80deb1fe,0x9bdc06a7,0xc19bf174,
      0xe49b69c1,0xefbe4786,0x0fc19dc6,0x240ca1cc,0x2de92c6f,0x4a7484aa,0x5cb0a9dc,0x76f988da,
      0x983e5152,0xa831c66d,0xb00327c8,0xbf597fc7,0xc6e00bf3,0xd5a79147,0x06ca6351,0x14292967,
      0x27b70a85,0x2e1b2138,0x4d2c6dfc,0x53380d13,0x650a7354,0x766a0abb,0x81c2c92e,0x92722c85,
      0xa2bfe8a1,0xa81a664b,0xc24b8b70,0xc76c51a3,0xd192e819,0xd6990624,0xf40e3585,0x106aa070,
      0x19a4c116,0x1e376c08,0x2748774c,0x34b0bcb5,0x391c0cb3,0x4ed8aa4a,0x5b9cca4f,0x682e6ff3,
      0x748f82ee,0x78a5636f,0x84c87814,0x8cc70208,0x90befffa,0xa4506ceb,0xbef9a3f7,0xc67178f2
    ];
    const H = [0x6a09e667,0xbb67ae85,0x3c6ef372,0xa54ff53a,0x510e527f,0x9b05688c,0x1f83d9ab,0x5be0cd19];
    const l = bytes.length * 8;
    const padLen = ((bytes.length + 9 + 63) >> 6) << 6;
    const buf = new Uint8Array(padLen);
    buf.set(bytes);
    buf[bytes.length] = 0x80;
    const view = new DataView(buf.buffer);
    view.setUint32(padLen - 4, l >>> 0, false);
    view.setUint32(padLen - 8, Math.floor(l / 0x100000000), false);
    const W = new Uint32Array(64);
    const rotr = (x, n) => (x >>> n) | (x << (32 - n));

    for (let i = 0; i < padLen; i += 64) {
      for (let t = 0; t < 16; t++) W[t] = view.getUint32(i + t * 4, false);
      for (let t = 16; t < 64; t++) {
        const s0 = rotr(W[t - 15], 7) ^ rotr(W[t - 15], 18) ^ (W[t - 15] >>> 3);
        const s1 = rotr(W[t - 2], 17) ^ rotr(W[t - 2], 19) ^ (W[t - 2] >>> 10);
        W[t] = (W[t - 16] + s0 + W[t - 7] + s1) >>> 0;
      }
      let [a, b, c, d, e, f, g, h] = H;
      for (let t = 0; t < 64; t++) {
        const S1 = rotr(e, 6) ^ rotr(e, 11) ^ rotr(e, 25);
        const ch = (e & f) ^ (~e & g);
        const temp1 = (h + S1 + ch + K[t] + W[t]) >>> 0;
        const S0 = rotr(a, 2) ^ rotr(a, 13) ^ rotr(a, 22);
        const maj = (a & b) ^ (a & c) ^ (b & c);
        const temp2 = (S0 + maj) >>> 0;
        h = g; g = f; f = e; e = (d + temp1) >>> 0;
        d = c; c = b; b = a; a = (temp1 + temp2) >>> 0;
      }
      H[0] = (H[0] + a) >>> 0; H[1] = (H[1] + b) >>> 0; H[2] = (H[2] + c) >>> 0; H[3] = (H[3] + d) >>> 0;
      H[4] = (H[4] + e) >>> 0; H[5] = (H[5] + f) >>> 0; H[6] = (H[6] + g) >>> 0; H[7] = (H[7] + h) >>> 0;
    }
    return H.map((v) => v.toString(16).padStart(8, "0")).join("");
  }

  // Luhn kart numarası doğrulaması (CardPayment.isValid ile birebir)
  function isValidCardLuhn(input) {
    const digits = String(input || "").replace(/\D/g, "");
    if (digits.length < 13 || digits.length > 19) return false;
    let sum = 0;
    let alt = false;
    for (let i = digits.length - 1; i >= 0; i--) {
      let n = digits.charCodeAt(i) - 48;
      if (alt) {
        n *= 2;
        if (n > 9) n -= 9;
      }
      sum += n;
      alt = !alt;
    }
    return sum % 10 === 0;
  }

  function menuById(id) {
    return MENU_ITEMS.find((m) => m.id === id) || MENU_ITEMS[0];
  }

  function defaultConfigFor(item) {
    return {
      itemId: item.id,
      size: "MEDIUM",
      milk: item.defaultMilk,
      shots: item.defaultShots,
      syrups: { VANILLA: 0, CARAMEL: 0, HAZELNUT: 0 },
      sweetness: "MEDIUM",
      extras: []
    };
  }

  function cloneConfig(cfg) {
    return {
      itemId: cfg.itemId,
      size: cfg.size,
      milk: cfg.milk,
      shots: cfg.shots,
      syrups: { VANILLA: cfg.syrups?.VANILLA || 0, CARAMEL: cfg.syrups?.CARAMEL || 0, HAZELNUT: cfg.syrups?.HAZELNUT || 0 },
      sweetness: cfg.sweetness,
      extras: [...(cfg.extras || [])].sort()
    };
  }

  function configKey(cfg) {
    const c = cloneConfig(cfg);
    return JSON.stringify(c);
  }

  // Decorator zincirinin birebir fiyat, kalori ve etiket hesabı
  function evaluateBeverage(cfg) {
    const item = menuById(cfg.itemId);
    const size = SIZES[cfg.size] || SIZES.MEDIUM;
    const milk = MILKS[cfg.milk] || MILKS[item.defaultMilk];
    const sweetness = SWEETNESS[cfg.sweetness] || SWEETNESS.MEDIUM;
    const shotDiff = cfg.shots - item.defaultShots;

    let price = item.basePrice + size.priceDelta + milk.price + Math.max(0, shotDiff) * 12;
    let calories = item.baseCalories + size.calorieDelta + milk.calories + shotDiff * 5 + sweetness.calories;
    const tags = [size.label];

    if (milk.id !== "NONE") tags.push(milk.label);
    if (shotDiff > 0) tags.push(`+${shotDiff} Shot`);
    else if (shotDiff < 0) tags.push(`${cfg.shots} Shot (Hafif)`);

    Object.keys(SYRUPS).forEach((k) => {
      const pumps = cfg.syrups?.[k] || 0;
      if (pumps > 0) {
        const s = SYRUPS[k];
        price += s.pricePerPump * pumps;
        calories += s.caloriesPerPump * pumps;
        tags.push(pumps > 1 ? `${s.shortLabel} x${pumps}` : s.shortLabel);
      }
    });

    if (sweetness.id !== "MEDIUM") tags.push(`${sweetness.label} Tatlı`);

    (cfg.extras || []).forEach((exKey) => {
      const ex = EXTRAS[exKey];
      if (ex) {
        price += ex.price;
        calories += ex.calories;
        tags.push(ex.label);
      }
    });

    return { item, price, calories, tags };
  }

  // Kullanıcı yetki ve seviye kuralları (User.java ile birebir)
  function canAccessBaristaPanel(user) {
    return Boolean(user && user.id && user.id.trim().toUpperCase().startsWith(BARISTA_ID_PREFIX));
  }

  function membershipTier(user) {
    if (!user) return "";
    if (canAccessBaristaPanel(user)) return "Coffee Java Barista Ekibi";
    if (user.points >= 1500) return "Coffee Java Platinum Üye";
    if (user.points >= 500) return "Coffee Java Gold Üye";
    return "Coffee Java Standart Üye";
  }

  function userInitials(name) {
    if (!name || !name.trim()) return "U";
    return name.trim().split(/\s+/).slice(0, 2).map((p) => p[0]).join("").toLocaleUpperCase("tr-TR");
  }

  // --- Uygulama Durumu ---
  const state = {
    usersStore: null,
    ordersStore: null,
    settings: {
      branch: BRANCHES[0],
      notifications: true,
      autoBarista: true,
      baristaSeconds: 10
    },
    currentUser: null,
    authTab: "LOGIN",
    authError: "",
    page: "MENU",
    menuCategory: "ALL",
    menuQuery: "",
    cart: [], // [{ id, config, quantity }]
    discount: null,
    discountMessage: "",
    discountValid: false,
    paymentMethod: "CARD",
    workshop: {
      editingCartId: null,
      config: defaultConfigFor(MENU_ITEMS[2]),
      quantity: 1
    },
    baristaTick: 0
  };

  function saveUsersStore() {
    localStorage.setItem(STORAGE_KEYS.USERS, JSON.stringify(state.usersStore));
  }

  function saveOrdersStore() {
    localStorage.setItem(STORAGE_KEYS.ORDERS, JSON.stringify(state.ordersStore));
  }

  function saveSettings() {
    localStorage.setItem(STORAGE_KEYS.SETTINGS, JSON.stringify(state.settings));
  }

  function saveSession() {
    if (state.currentUser) {
      localStorage.setItem(STORAGE_KEYS.SESSION, state.currentUser.id);
    } else {
      localStorage.removeItem(STORAGE_KEYS.SESSION);
    }
  }

  function ensureUserOrderBucket(userId) {
    if (!userId) return;
    const key = userId.trim().toUpperCase();
    if (!state.ordersStore.ordersByUser[key]) {
      state.ordersStore.ordersByUser[key] = [];
      saveOrdersStore();
    }
  }

  function allOrdersFlat() {
    const list = [];
    const map = state.ordersStore?.ordersByUser || {};
    Object.keys(map).forEach((uid) => {
      (map[uid] || []).forEach((o) => list.push(o));
    });
    return list.sort((a, b) => a.number - b.number);
  }

  function userPersonalOrders(user) {
    if (!user || !user.id) return [];
    const key = user.id.trim().toUpperCase();
    const list = state.ordersStore?.ordersByUser?.[key] || [];
    return [...list].sort((a, b) => b.number - a.number);
  }

  function activeQueueOrders() {
    return allOrdersFlat().filter((o) => o.status !== "DELIVERED");
  }

  function orderEstimatedMinutes(order) {
    const count = (order.items || []).reduce((acc, i) => acc + (i.quantity || 1), 0);
    if (order.status === "RECEIVED") return 2 + count * 2;
    if (order.status === "PREPARING") return Math.max(2, count + 1);
    return 0;
  }

  function orderDetailedItems(order) {
    if (!order.items || !order.items.length) return "-";
    return order.items.map((it) => {
      const bev = evaluateBeverage({
        itemId: it.itemId,
        size: it.size,
        milk: it.milk,
        shots: it.shots,
        syrups: it.syrups || {},
        sweetness: it.sweetness,
        extras: it.extras || []
      });
      const tagPart = bev.tags.length ? ` [${bev.tags.join(", ")}]` : "";
      return `${it.quantity}x ${bev.item.name}${tagPart}`;
    }).join(", ");
  }

  function orderShortSummary(order) {
    if (!order.items || !order.items.length) return "-";
    const first = order.items[0];
    const bev = evaluateBeverage({
      itemId: first.itemId,
      size: first.size,
      milk: first.milk,
      shots: first.shots,
      syrups: first.syrups || {},
      sweetness: first.sweetness,
      extras: first.extras || []
    });
    let s = `${first.quantity > 1 ? first.quantity + "x " : ""}${bev.item.name}`;
    if (bev.tags.length) s += ` [${bev.tags.join(", ")}]`;
    if (order.items.length > 1) s += `  +${order.items.length - 1} ürün`;
    return s;
  }

  // --- Bildirim (Toast) ---
  function toast(title, msg) {
    const wrap = document.getElementById("toast-container");
    if (!wrap) return;
    const el = document.createElement("div");
    el.className = "toast";
    el.innerHTML = `<div class="toast-title">${esc(title)}</div>${msg ? `<div class="toast-msg">${esc(msg)}</div>` : ""}`;
    wrap.appendChild(el);
    setTimeout(() => {
      el.style.opacity = "0";
      setTimeout(() => el.remove(), 220);
    }, 3200);
  }

  // --- Sepet Hesaplamaları ---
  function cartTotals() {
    let baseTotal = 0;
    let subtotal = 0;
    let count = 0;
    state.cart.forEach((ci) => {
      const bev = evaluateBeverage(ci.config);
      baseTotal += bev.item.basePrice * ci.quantity;
      subtotal += bev.price * ci.quantity;
      count += ci.quantity;
    });
    const extrasTotal = subtotal - baseTotal;
    let discountAmount = 0;
    if (state.discount) {
      if (state.discount.type === "PERCENT") {
        discountAmount = Math.round(subtotal * state.discount.value) / 100;
      } else if (subtotal >= state.discount.min) {
        discountAmount = Math.min(state.discount.value, subtotal);
      }
    }
    const total = Math.max(0, subtotal - discountAmount);
    return { baseTotal, extrasTotal, subtotal, discountAmount, total, count };
  }

  function addToCart(config, quantity) {
    const key = configKey(config);
    const existing = state.cart.find((c) => configKey(c.config) === key);
    if (existing) {
      existing.quantity += quantity;
    } else {
      state.cart.push({
        id: "c_" + Date.now() + "_" + Math.random().toString(36).slice(2, 7),
        config: cloneConfig(config),
        quantity
      });
    }
    const item = menuById(config.itemId);
    toast("Sepete eklendi", `${quantity}x ${item.name}`);
    render();
  }

  // --- Sipariş İlerletme & Kalıcı Kayıt ---
  function advanceOrder(orderNumber) {
    const map = state.ordersStore.ordersByUser;
    let target = null;
    Object.keys(map).forEach((uid) => {
      (map[uid] || []).forEach((o) => {
        if (o.number === orderNumber) target = o;
      });
    });
    if (!target || target.status === "DELIVERED") return;
    target.status = ORDER_STATUS[target.status].next;
    saveOrdersStore();

    if (state.currentUser && state.settings.notifications && target.userId === state.currentUser.id) {
      const messages = {
        PREPARING: ["Siparişiniz hazırlanıyor...", "Birazdan hazır olacak!"],
        READY:     ["Siparişiniz hazır!", `#${target.number} tezgahta sizi bekliyor.`],
        DELIVERED: ["Afiyet olsun!", `#${target.number} teslim edildi.`]
      };
      const m = messages[target.status];
      if (m) toast(m[0], m[1]);
    }
    render();
  }

  // --- JSON Dışa Aktarma ---
  function downloadJsonFile(filename, dataObj) {
    const blob = new Blob([JSON.stringify(dataObj, null, 2)], { type: "application/json;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
  }

  function downloadDesktopJarButton(extraClass) {
    return `<a class="btn btn-download ${extraClass || ""}" href="./downloads/coffee-java.jar" download="coffee-java.jar" title="Java 21 masaüstü uygulamasını (.jar) indir">⬇ Masaüstü (.jar) İndir</a>`;
  }

  // --- Sayfa Yönlendirme (BSR Korumalı) ---
  function go(page) {
    if (!state.currentUser) {
      render();
      return;
    }
    if (page === "BARISTA" && !canAccessBaristaPanel(state.currentUser)) {
      toast("Yetkisiz Erişim", "Barista Paneline yalnızca BSR kodlu kullanıcılar ulaşabilir.");
      state.page = "MENU";
      render();
      return;
    }
    state.page = page;
    render();
  }

  // --- Görünüm Render ---
  function render() {
    const root = document.getElementById("app");
    if (!state.currentUser) {
      root.innerHTML = renderAuth();
      bindAuthEvents();
      return;
    }
    if (state.page === "BARISTA" && !canAccessBaristaPanel(state.currentUser)) {
      state.page = "MENU";
    }
    root.innerHTML = `
      <div class="app-shell">
        ${renderSidebar()}
        <main class="main-area">
          ${renderCurrentPage()}
        </main>
      </div>
    `;
    bindAppEvents();
  }

  function renderAuth() {
    const remembered = state.usersStore.lastRememberedEmail || "";
    const isLogin = state.authTab === "LOGIN";
    return `
      <div class="auth-wrapper">
        <div class="auth-shell">
          <div class="auth-showcase">
            <div>
              <div class="brand-row">
                ${imgTag("brand/logo.png", "brand-logo", "Coffee Java")}
                <div>
                  <div class="brand-title">Coffee Java</div>
                  <div class="brand-sub">Good Coffee, Good Mood.</div>
                </div>
              </div>
            </div>

            ${imgTag("coffees/coffee_java_special.jpg", "showcase-hero", "Coffee Java Special")}

            <div class="feature-list">
              <div class="feature-item"><span class="feature-dot">☕</span><span>Kahveni damak tadına göre katman katman özelleştir</span></div>
              <div class="feature-item"><span class="feature-dot">★</span><span>Her siparişte Coffee Java Yıldız Puan kazan</span></div>
              <div class="feature-item"><span class="feature-dot">🔒</span><span>Kişiye özel sipariş geçmişin kalıcı olarak saklanır</span></div>
              <div style="margin-top:8px;">
                ${downloadDesktopJarButton("w-full")}
              </div>
            </div>
          </div>

          <div class="auth-form-side">
            <div class="auth-tabs">
              <button class="tile-btn ${isLogin ? "active" : ""}" data-auth-tab="LOGIN">Giriş Yap</button>
              <button class="tile-btn ${!isLogin ? "active" : ""}" data-auth-tab="REGISTER">Yeni Kullanıcı Kaydı</button>
            </div>

            ${isLogin ? `
              <form id="login-form">
                <h2 style="font-size:21px;margin-bottom:4px;">Tekrar Hoş Geldiniz</h2>
                <p style="color:var(--muted);font-size:13px;margin-bottom:16px;">Sipariş vermek ve puanlarınızı kullanmak için giriş yapın.</p>

                <div class="field-group">
                  <label class="field-label">E-posta Adresi</label>
                  <input type="email" id="login-email" value="${esc(remembered)}" placeholder="ornek@eposta.com" required />
                </div>
                <div class="field-group">
                  <label class="field-label">Şifre</label>
                  <input type="password" id="login-password" placeholder="Şifrenizi girin" required />
                </div>
                <label style="display:inline-flex;align-items:center;gap:8px;color:var(--muted);font-size:13px;cursor:pointer;">
                  <input type="checkbox" id="login-remember" ${remembered ? "checked" : ""} /> Beni hatırla
                </label>

                <div class="form-error">${esc(state.authError)}</div>

                <button type="submit" class="btn btn-primary" style="width:100%;margin-top:4px;">Giriş Yap →</button>

                <div class="demo-box">
                  <div class="demo-title">Hızlı Demo Girişi (Şifre: 123456)</div>
                  <div class="grid-2">
                    <button type="button" class="btn btn-secondary" data-demo="sabri@coffeejava.app">Sabri Yılmaz (USR-1001)</button>
                    <button type="button" class="btn btn-secondary" data-demo="barista@coffeejava.app">Basri Arın (BSR-1001)</button>
                  </div>
                </div>

                <div style="margin-top:14px;">
                  <button type="button" class="btn-link" data-auth-tab="REGISTER">Hesabınız yok mu? Yeni Kullanıcı Kaydı Oluşturun →</button>
                </div>
              </form>
            ` : `
              <form id="register-form">
                <h2 style="font-size:20px;margin-bottom:4px;">Yeni Hesap Oluştur</h2>
                <p style="color:var(--muted);font-size:13px;margin-bottom:14px;">Üye olun, ilk kayda özel +${WELCOME_POINTS} ★ hoş geldin puanı kazanın.</p>

                <div class="field-group">
                  <label class="field-label">Ad Soyad</label>
                  <input type="text" id="reg-name" placeholder="Adınız Soyadınız" required />
                </div>
                <div class="grid-2">
                  <div class="field-group">
                    <label class="field-label">E-posta Adresi</label>
                    <input type="email" id="reg-email" placeholder="ad@eposta.com" required />
                  </div>
                  <div class="field-group">
                    <label class="field-label">Telefon Numarası</label>
                    <input type="tel" id="reg-phone" placeholder="05XX XXX XX XX" />
                  </div>
                </div>
                <div class="field-group">
                  <label class="field-label">Favori Şube</label>
                  <select id="reg-branch">
                    ${BRANCHES.map((b) => `<option value="${esc(b)}">${esc(b)}</option>`).join("")}
                  </select>
                </div>
                <div class="grid-2">
                  <div class="field-group">
                    <label class="field-label">Şifre</label>
                    <input type="password" id="reg-password" placeholder="En az 6 karakter" required />
                  </div>
                  <div class="field-group">
                    <label class="field-label">Şifre Tekrar</label>
                    <input type="password" id="reg-confirm" placeholder="Şifreyi tekrar girin" required />
                  </div>
                </div>

                <div class="form-error">${esc(state.authError)}</div>

                <button type="submit" class="btn btn-primary" style="width:100%;">Kayıt Ol ve Giriş Yap →</button>
                <div style="margin-top:10px;">
                  <button type="button" class="btn-link" data-auth-tab="LOGIN">Zaten hesabınız var mı? Giriş Yapın</button>
                </div>
              </form>
            `}
          </div>
        </div>
      </div>
    `;
  }

  function renderAvatar(user, large) {
    const cls = large ? "avatar lg" : "avatar";
    if (user && user.avatar) {
      return `<div class="${cls}">${imgTag(user.avatar, "", user.name)}</div>`;
    }
    return `<div class="${cls}">${esc(userInitials(user?.name))}</div>`;
  }

  function renderSidebar() {
    const u = state.currentUser;
    const isBsr = canAccessBaristaPanel(u);
    const activeKey = (state.page === "CUSTOMIZE" || state.page === "CHECKOUT") ? "MENU" : state.page;

    const navItems = [
      { id: "MENU",     icon: "☕", label: "Sipariş Ver" },
      { id: "TRACKING", icon: "🕒", label: "Sipariş Takip" },
      { id: "PROFILE",  icon: "👤", label: "Profilim" }
    ];
    // Barista Paneli YALNIZCA kodu BSR ile başlayan kullanıcılara gösterilir; USR kodlular görmez
    if (isBsr) {
      navItems.push({ id: "BARISTA", icon: "🧑‍🍳", label: "Barista Paneli" });
    }
    navItems.push({ id: "SETTINGS", icon: "⚙️", label: "Ayarlar" });

    return `
      <aside class="sidebar">
        <div>
          <div class="sidebar-brand">
            ${imgTag("brand/logo.png", "brand-logo", "Coffee Java")}
            <div style="font-size:20px;font-weight:800;margin-top:8px;">Coffee Java</div>
            <div class="brand-sub">Good Coffee, Good Mood.</div>
          </div>
          <nav class="nav-list">
            ${navItems.map((n) => `
              <button class="nav-btn ${activeKey === n.id ? "active" : ""}" data-nav="${n.id}">
                <span>${n.icon}</span><span>${esc(n.label)}</span>
              </button>
            `).join("")}
          </nav>
        </div>

        <div class="sidebar-bottom">
          ${downloadDesktopJarButton()}
          <div class="user-card" data-nav="PROFILE" title="Profil sayfasına git">
            ${renderAvatar(u, false)}
            <div style="overflow:hidden;">
              <div style="font-weight:700;font-size:13px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(u.name)}</div>
              <div style="color:var(--muted);font-size:11.5px;">${esc(u.id)} • ${u.points} ★</div>
            </div>
          </div>
          <button class="btn-link" id="logout-btn" style="text-align:left;color:var(--muted);">⎋ Çıkış Yap</button>
        </div>
      </aside>
    `;
  }

  function renderCurrentPage() {
    switch (state.page) {
      case "CUSTOMIZE": return renderCustomizePage();
      case "CHECKOUT":  return renderCheckoutPage();
      case "TRACKING":  return renderTrackingPage();
      case "BARISTA":   return renderBaristaPage();
      case "PROFILE":   return renderProfilePage();
      case "SETTINGS":  return renderSettingsPage();
      case "MENU":
      default:          return renderMenuPage();
    }
  }

  function renderMenuPage() {
    const q = state.menuQuery.trim().toLocaleLowerCase("tr-TR");
    const filtered = MENU_ITEMS.filter((it) => {
      const catOk = state.menuCategory === "ALL" || it.category === state.menuCategory;
      const qOk = !q || it.name.toLocaleLowerCase("tr-TR").includes(q) || it.description.toLocaleLowerCase("tr-TR").includes(q);
      return catOk && qOk;
    });
    const totals = cartTotals();

    return `
      <div class="menu-layout">
        <div>
          <div class="topbar">
            <div class="branch-bar">
              <select id="menu-branch" style="width:auto;min-width:235px;">
                ${BRANCHES.map((b) => `<option value="${esc(b)}" ${b === state.settings.branch ? "selected" : ""}>📍 ${esc(b)}</option>`).join("")}
              </select>
              <span class="status-pill">● Açık</span>
            </div>
            <div style="min-width:250px;flex:1;max-width:340px;">
              <input type="text" id="menu-search" value="${esc(state.menuQuery)}" placeholder="🔍 Kahve veya içerik ara..." />
            </div>
          </div>

          <div class="cat-bar">
            ${CATEGORIES.map((c) => `
              <button class="tile-btn ${state.menuCategory === c.id ? "active" : ""}" data-cat="${c.id}">${esc(c.label)}</button>
            `).join("")}
          </div>

          <div class="product-grid">
            ${filtered.map((it) => `
              <div class="product-card" data-customize="${it.id}">
                ${imgTag("coffees/" + it.image, "product-img", it.name)}
                <div style="display:flex;justify-content:space-between;align-items:baseline;gap:6px;">
                  <div class="product-title">${esc(it.name)}</div>
                  <span style="font-size:11.5px;color:var(--muted);">${it.baseCalories} kcal</span>
                </div>
                <div class="product-desc">${esc(it.description)}</div>
                <div class="product-foot">
                  <span class="price-tag">${moneyShort(it.basePrice)}</span>
                  <button class="add-circle" data-quick-add="${it.id}" title="Standart orta boy sepete ekle">+</button>
                </div>
              </div>
            `).join("")}
          </div>
        </div>

        <div class="card mini-cart">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
            <span style="font-size:16.5px;font-weight:800;">Sepetim</span>
            <span class="tag-chip">${totals.count} ürün</span>
          </div>

          ${state.cart.length === 0 ? `
            <p style="color:var(--muted);font-size:13px;padding:18px 0;text-align:center;">
              Sepetiniz boş. Bir kahveye tıklayarak özelleştirin veya <b>+</b> ile hızlı ekleyin.
            </p>
          ` : `
            <div style="max-height:300px;overflow-y:auto;margin-bottom:12px;display:flex;flex-direction:column;gap:10px;">
              ${state.cart.map((ci) => {
                const bev = evaluateBeverage(ci.config);
                return `
                  <div style="background:var(--surface-2);border:1px solid var(--border);border-radius:12px;padding:9px 10px;">
                    <div style="display:flex;justify-content:space-between;font-weight:700;font-size:13px;">
                      <span>${esc(bev.item.name)}</span>
                      <span style="color:var(--accent);">${money(bev.price * ci.quantity)}</span>
                    </div>
                    <div style="font-size:11.5px;color:var(--muted);margin:3px 0 7px;">${esc(bev.tags.join(", "))}</div>
                    <div style="display:flex;justify-content:space-between;align-items:center;">
                      <div class="stepper">
                        <button data-cart-dec="${ci.id}">−</button>
                        <span>${ci.quantity}</span>
                        <button data-cart-inc="${ci.id}">+</button>
                      </div>
                      <button class="btn-link" style="font-size:12px;" data-cart-edit="${ci.id}">Düzenle</button>
                    </div>
                  </div>
                `;
              }).join("")}
            </div>
          `}

          <div class="divider"></div>
          <div class="summary-row"><span style="color:var(--muted);">Baz Toplam:</span><span>${money(totals.baseTotal)}</span></div>
          <div class="summary-row"><span style="color:var(--muted);">Özelleştirmeler:</span><span>+${money(totals.extrasTotal)}</span></div>
          <div class="summary-row" style="font-size:16px;font-weight:800;margin-top:6px;">
            <span>Toplam:</span><span style="color:var(--accent);">${money(totals.subtotal)}</span>
          </div>
          <button class="btn btn-primary" style="width:100%;margin-top:10px;" data-nav="CHECKOUT" ${state.cart.length === 0 ? "disabled" : ""}>
            Sepete & Ödemeye Git →
          </button>
        </div>
      </div>
    `;
  }

  function renderLayeredCupHtml(cfg) {
    const item = menuById(cfg.itemId);
    const size = SIZES[cfg.size] || SIZES.MEDIUM;
    const milk = MILKS[cfg.milk] || MILKS.NONE;
    const isMatcha = item.id.startsWith("matcha");
    const hasCream = (cfg.extras || []).includes("CREAM");
    const hasChoc = (cfg.extras || []).includes("CHOCOLATE_SAUCE");
    const hasCin = (cfg.extras || []).includes("CINNAMON");
    const hasIce = item.cold || (cfg.extras || []).includes("EXTRA_ICE");

    const baseColor = isMatcha ? "#5F8D4E" : "#3E2111";
    const baseHeight = Math.min(48, 18 + cfg.shots * 9);
    const totalSyrups = Object.values(cfg.syrups || {}).reduce((a, b) => a + b, 0);

    return `
      <div class="cup-stage">
        <div class="layered-cup" style="height:${size.cupH}px;">
          <div class="cup-layer" style="height:${baseHeight}%;background:${baseColor};">
            ${isMatcha ? "Matcha" : `Espresso ${cfg.shots}x`}
          </div>
          ${totalSyrups > 0 ? `<div class="cup-layer" style="height:12%;background:#C77D32;">Şurup (${totalSyrups}p)</div>` : ""}
          ${hasChoc ? `<div class="cup-layer" style="height:10%;background:#2A140A;">Çikolata</div>` : ""}
          ${milk.color ? `<div class="cup-layer" style="flex:1;background:${milk.color};color:#2B2119;">${esc(milk.label)}</div>` : ""}
          ${hasCream ? `<div class="cup-layer" style="height:16%;background:#FFF8EE;color:#2B2119;">Krema${hasCin ? " + Tarçın" : ""}</div>` : ""}
          ${hasIce ? `<div style="position:absolute;top:8px;right:8px;font-size:13px;" title="Buzlu">🧊</div>` : ""}
        </div>
      </div>
    `;
  }

  function renderCustomizePage() {
    const cfg = state.workshop.config;
    const bev = evaluateBeverage(cfg);
    const isEditing = Boolean(state.workshop.editingCartId);

    return `
      <div>
        <button class="btn-link" style="color:var(--muted);margin-bottom:8px;" data-nav="${isEditing ? "CHECKOUT" : "MENU"}">← Geri Dön</button>
        <div class="page-title">${esc(bev.item.name)} — Kahve Özelleştirme Atölyesi</div>

        <div class="customize-layout">
          <div class="card">
            <div class="section-title">1. Boyut Seçimi</div>
            <div class="option-grid-3">
              ${Object.values(SIZES).map((s) => `
                <button class="tile-btn ${cfg.size === s.id ? "active" : ""}" data-ws-size="${s.id}">
                  <div>
                    <div><b>${s.code}</b> (${s.volume})</div>
                    <div style="font-size:11.5px;opacity:0.8;">${s.priceDelta > 0 ? "+" + moneyShort(s.priceDelta) : "Standart"}</div>
                  </div>
                </button>
              `).join("")}
            </div>

            <div class="section-title">2. Süt Seçeneği</div>
            <div class="option-grid-wrap">
              ${Object.values(MILKS).map((m) => `
                <button class="tile-btn ${cfg.milk === m.id ? "active" : ""}" data-ws-milk="${m.id}">
                  ${esc(m.label)} ${m.price > 0 ? `( +${moneyShort(m.price)} )` : ""}
                </button>
              `).join("")}
            </div>

            <div class="section-title">3. ${bev.item.id.startsWith("matcha") ? "Matcha" : "Espresso"} Shot (1–4)</div>
            <div style="margin-bottom:16px;display:flex;align-items:center;gap:12px;">
              <div class="stepper">
                <button data-ws-shot="-1">−</button>
                <span>${cfg.shots}</span>
                <button data-ws-shot="1">+</button>
              </div>
              <span style="color:var(--muted);font-size:12.5px;">Varsayılan: ${bev.item.defaultShots} shot (ekstra shot +₺12)</span>
            </div>

            <div class="section-title">4. Şuruplar & Pompa Sayısı (0–4)</div>
            <div style="margin-bottom:16px;">
              ${Object.values(SYRUPS).map((s) => {
                const p = cfg.syrups?.[s.id] || 0;
                return `
                  <div class="syrup-row">
                    <div>
                      <div style="font-weight:600;">${esc(s.label)}</div>
                      <div style="font-size:11.5px;color:var(--muted);">+${moneyShort(s.pricePerPump)} / pompa • ${s.caloriesPerPump} kcal</div>
                    </div>
                    <div class="stepper">
                      <button data-ws-syrup="${s.id}" data-delta="-1">−</button>
                      <span>${p}</span>
                      <button data-ws-syrup="${s.id}" data-delta="1">+</button>
                    </div>
                  </div>
                `;
              }).join("")}
            </div>

            <div class="section-title">5. Tatlılık Derecesi</div>
            <div class="option-grid-3">
              ${Object.values(SWEETNESS).map((sw) => `
                <button class="tile-btn ${cfg.sweetness === sw.id ? "active" : ""}" data-ws-sweet="${sw.id}">
                  ${esc(sw.label)} (${sw.calories} kcal)
                </button>
              `).join("")}
            </div>

            <div class="section-title">6. Ekstralar</div>
            <div class="option-grid-wrap" style="margin-bottom:0;">
              ${Object.values(EXTRAS).map((ex) => {
                const on = (cfg.extras || []).includes(ex.id);
                return `
                  <button class="tile-btn ${on ? "active" : ""}" data-ws-extra="${ex.id}">
                    ${on ? "✓ " : ""}${esc(ex.label)} ${ex.price > 0 ? `(+${moneyShort(ex.price)})` : "(Ücretsiz)"}
                  </button>
                `;
              }).join("")}
            </div>
          </div>

          <div class="card cup-preview-box">
            <div style="font-weight:800;font-size:16px;">Canlı Bardak Önizlemesi</div>
            ${renderLayeredCupHtml(cfg)}

            <div class="chip-wrap" style="justify-content:center;margin-bottom:12px;">
              ${bev.tags.map((t) => `<span class="tag-chip">${esc(t)}</span>`).join("")}
            </div>

            <div style="display:flex;justify-content:space-around;margin-bottom:14px;">
              <div>
                <div style="font-size:11.5px;color:var(--muted);">Birim Fiyat</div>
                <div style="font-size:21px;font-weight:800;color:var(--accent);">${money(bev.price)}</div>
              </div>
              <div>
                <div style="font-size:11.5px;color:var(--muted);">Enerji</div>
                <div style="font-size:21px;font-weight:800;">${bev.calories} kcal</div>
              </div>
            </div>

            <div style="display:flex;align-items:center;justify-content:center;gap:12px;margin-bottom:14px;">
              <span style="color:var(--muted);">Adet:</span>
              <div class="stepper">
                <button data-ws-qty="-1">−</button>
                <span>${state.workshop.quantity}</span>
                <button data-ws-qty="1">+</button>
              </div>
            </div>

            <button class="btn btn-primary" style="width:100%;" id="ws-commit-btn">
              ${isEditing ? "Değişiklikleri Kaydet" : "Sepete Ekle"} (${money(bev.price * state.workshop.quantity)})
            </button>
          </div>
        </div>
      </div>
    `;
  }

  function renderCheckoutPage() {
    const totals = cartTotals();
    return `
      <div>
        <button class="btn-link" style="color:var(--muted);margin-bottom:8px;" data-nav="MENU">← Alışverişe Devam Et</button>
        <div class="page-title">Sepetim & Ödeme</div>

        <div class="checkout-layout">
          <div>
            ${state.cart.length === 0 ? `
              <div class="card" style="text-align:center;padding:42px 20px;color:var(--muted);">
                Sepetiniz boş. Menüden kahvenizi seçip özelleştirebilirsiniz.
              </div>
            ` : state.cart.map((ci) => {
              const bev = evaluateBeverage(ci.config);
              return `
                <div class="card cart-item-row">
                  ${imgTag("coffees/" + bev.item.image, "cart-item-img", bev.item.name)}
                  <div>
                    <div style="font-size:15.5px;font-weight:700;margin-bottom:6px;">${esc(bev.item.name)}</div>
                    <div class="chip-wrap" style="margin-bottom:10px;">
                      ${bev.tags.map((t) => `<span class="tag-chip">${esc(t)}</span>`).join("")}
                    </div>
                    <div class="stepper">
                      <button data-cart-dec="${ci.id}">−</button>
                      <span>${ci.quantity}</span>
                      <button data-cart-inc="${ci.id}">+</button>
                    </div>
                  </div>
                  <div style="text-align:right;">
                    <div style="font-size:16px;font-weight:800;">${money(bev.price * ci.quantity)}</div>
                    <div style="font-size:12px;color:var(--muted);margin-bottom:12px;">${ci.quantity} x ${money(bev.price)}</div>
                    <div style="display:flex;gap:6px;justify-content:flex-end;">
                      <button class="btn btn-secondary" style="padding:6px 11px;font-size:12.5px;" data-cart-edit="${ci.id}">Düzenle</button>
                      <button class="btn btn-danger" style="padding:6px 11px;font-size:12.5px;" data-cart-del="${ci.id}">Sil</button>
                    </div>
                  </div>
                </div>
              `;
            }).join("")}
          </div>

          <div class="card">
            <div style="font-size:17px;font-weight:800;margin-bottom:14px;">Sipariş Özeti</div>
            <div class="summary-row"><span style="color:var(--muted);">Ara Toplam:</span><span>${money(totals.subtotal)}</span></div>
            <div class="summary-row">
              <span style="color:var(--muted);">İndirim${state.discount ? ` (${state.discount.code})` : ""}:</span>
              <span style="color:var(--danger);">-${money(totals.discountAmount)}</span>
            </div>
            <div class="divider"></div>
            <div class="summary-row" style="font-size:17px;font-weight:800;margin-bottom:16px;">
              <span>Genel Toplam:</span><span style="color:var(--accent);font-size:21px;">${money(totals.total)}</span>
            </div>

            <div style="display:flex;gap:8px;margin-bottom:4px;">
              <input type="text" id="discount-input" value="${esc(state.discount?.code || "")}" placeholder="İndirim Kodu (COFFEEJAVA10)" />
              <button class="btn btn-secondary" id="apply-discount-btn">Uygula</button>
            </div>
            <div style="min-height:18px;font-size:12px;margin-bottom:14px;color:${state.discountValid ? "var(--success)" : "var(--danger)"};">
              ${esc(state.discountMessage)}
            </div>

            <div class="section-title">Ödeme Yöntemi</div>
            <div style="display:flex;flex-direction:column;gap:8px;margin-bottom:18px;">
              <button class="tile-btn ${state.paymentMethod === "CARD" ? "active" : ""}" style="justify-content:flex-start;" data-pay-method="CARD">💳 Kredi / Banka Kartı</button>
              <button class="tile-btn ${state.paymentMethod === "CASH" ? "active" : ""}" style="justify-content:flex-start;" data-pay-method="CASH">💵 Nakit (Kasada)</button>
              <button class="tile-btn ${state.paymentMethod === "QR" ? "active" : ""}" style="justify-content:flex-start;" data-pay-method="QR">📱 Coffee Java Pay / QR (2x puan)</button>
            </div>

            <button class="btn btn-primary" style="width:100%;" id="complete-pay-btn" ${state.cart.length === 0 ? "disabled" : ""}>
              Siparişi Tamamla & Öde (${money(totals.total)}) →
            </button>
          </div>
        </div>
      </div>
    `;
  }

  function renderQueueListHtml(title) {
    const queue = activeQueueOrders();
    const myLatest = userPersonalOrders(state.currentUser)[0]?.number;
    const isBsr = canAccessBaristaPanel(state.currentUser);

    return `
      <div class="card">
        <div style="font-size:15.5px;font-weight:800;margin-bottom:12px;">${esc(title)}</div>
        ${queue.length === 0 ? `<div style="color:var(--muted);">Kuyrukta bekleyen aktif sipariş yok.</div>` : queue.map((o) => {
          const st = ORDER_STATUS[o.status] || ORDER_STATUS.RECEIVED;
          const eta = orderEstimatedMinutes(o);
          const mine = myLatest === o.number;
          return `
            <div class="queue-row ${mine ? "mine" : ""}">
              <div>
                <b>#${o.number}${o.customerName ? ` (${esc(o.customerName)})` : ""}:</b>
                ${esc(orderShortSummary(o))} —
                <span style="color:var(--accent);font-weight:600;">${esc(st.shortLabel)}</span>
              </div>
              <div style="display:flex;align-items:center;gap:10px;">
                <span style="color:var(--accent);font-size:12.5px;">🕒 ${eta > 0 ? eta + " dk" : "Hazır"}</span>
                ${isBsr && st.actionLabel ? `
                  <button class="btn ${o.status !== "RECEIVED" || mine ? "btn-primary" : "btn-secondary"}" style="padding:7px 12px;font-size:12.5px;" data-advance-order="${o.number}">
                    ${esc(st.actionLabel)}
                  </button>
                ` : ""}
              </div>
            </div>
          `;
        }).join("")}
      </div>
    `;
  }

  function renderTrackingPage() {
    const u = state.currentUser;
    const isBsr = canAccessBaristaPanel(u);
    const latest = userPersonalOrders(u)[0];
    const stepList = [ORDER_STATUS.RECEIVED, ORDER_STATUS.PREPARING, ORDER_STATUS.READY, ORDER_STATUS.DELIVERED];

    return `
      <div>
        <div class="page-title">${isBsr ? "Sipariş Takip & Barista" : "Sipariş Takip"}</div>

        <div class="card" style="margin-bottom:16px;">
          ${!latest ? `
            <div style="font-size:16px;font-weight:700;margin-bottom:6px;">Henüz kişisel bir siparişiniz yok</div>
            <p style="color:var(--muted);margin-bottom:14px;">Menüden kahvenizi seçin, özelleştirin ve siparişinizi buradan canlı takip edin.</p>
            <button class="btn btn-primary" data-nav="MENU">Menüye Git</button>
          ` : (() => {
            const st = ORDER_STATUS[latest.status] || ORDER_STATUS.RECEIVED;
            const eta = orderEstimatedMinutes(latest);
            const etaText = latest.status === "DELIVERED"
              ? "Teslim edildi — afiyet olsun!"
              : eta === 0 ? "Siparişiniz tezgahta hazır!" : `Tahmini Süre: ${eta} dk`;
            return `
              <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
                <div style="font-size:17px;font-weight:800;">Sipariş Takip — ${esc(st.label)}</div>
                <span class="tag-chip" style="font-size:13px;padding:4px 12px;">Sipariş #${latest.number}</span>
              </div>

              <div class="steps-bar">
                ${stepList.map((step) => {
                  const done = step.order < st.order || st.id === "DELIVERED";
                  const active = step.order === st.order && st.id !== "DELIVERED";
                  return `<div class="step-pill ${done ? "done" : ""} ${active ? "active" : ""}">${done ? "✓ " : ""}${esc(step.label)}</div>`;
                }).join("")}
              </div>

              <div style="color:var(--accent);font-weight:700;margin-bottom:8px;">🕒 ${esc(etaText)}</div>
              <div style="font-size:13px;margin-bottom:6px;">• ${esc(orderDetailedItems(latest))}</div>
              <div style="font-size:12.5px;color:var(--muted);">
                ${esc(latest.branch)} • ${esc(latest.paymentName)} • ${esc(displayDate(latest.createdAt))} • Toplam ${money(latest.total)}
              </div>
            `;
          })()}
        </div>

        ${isBsr ? renderQueueListHtml("Barista Sipariş Kuyruğu (Aktif)") : ""}
      </div>
    `;
  }

  function renderBaristaPage() {
    if (!canAccessBaristaPanel(state.currentUser)) return "";
    const all = allOrdersFlat();
    const count = (s) => all.filter((o) => o.status === s).length;

    return `
      <div>
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:10px;margin-bottom:16px;">
          <div class="page-title" style="margin-bottom:0;">Barista Paneli</div>
          <label style="display:inline-flex;align-items:center;gap:8px;cursor:pointer;font-size:13.5px;">
            <input type="checkbox" id="barista-auto-toggle" ${state.settings.autoBarista ? "checked" : ""} />
            Otomatik barista simülasyonu
          </label>
        </div>

        <div class="stats-grid">
          <div class="card"><div style="color:var(--muted);">Bekleyen</div><div class="stat-value" style="color:var(--muted);">${count("RECEIVED")}</div></div>
          <div class="card"><div style="color:var(--muted);">Hazırlanıyor</div><div class="stat-value" style="color:var(--accent);">${count("PREPARING")}</div></div>
          <div class="card"><div style="color:var(--muted);">Hazır Bekliyor</div><div class="stat-value" style="color:var(--success);">${count("READY")}</div></div>
          <div class="card"><div style="color:var(--muted);">Teslim Edildi</div><div class="stat-value">${count("DELIVERED")}</div></div>
        </div>

        ${renderQueueListHtml("Aktif Sipariş Kuyruğu")}
      </div>
    `;
  }

  function renderProfilePage() {
    const u = state.currentUser;
    const myOrders = userPersonalOrders(u);
    const inCycle = u.points % REWARD_THRESHOLD;
    const toNext = REWARD_THRESHOLD - inCycle;
    const pct = Math.min(100, Math.round((inCycle / REWARD_THRESHOLD) * 100));

    return `
      <div>
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:10px;margin-bottom:16px;">
          <div class="page-title" style="margin-bottom:0;">Profilim</div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button class="btn btn-secondary" id="export-orders-btn">⬇ orders.json İndir</button>
            <button class="btn btn-secondary" id="edit-profile-btn">✎ Bilgilerimi Düzenle</button>
            <button class="btn btn-danger" id="profile-logout-btn">Oturumu Kapat</button>
          </div>
        </div>

        <div class="card profile-top">
          ${renderAvatar(u, true)}
          <div>
            <div style="font-size:19px;font-weight:800;">${esc(u.name)} <span style="color:var(--muted);font-size:14px;">(${esc(u.id)})</span></div>
            <div style="color:var(--muted);margin-top:2px;">${esc(u.email)}${u.phone ? " • " + esc(u.phone) : ""}</div>
            <div style="color:var(--accent);font-weight:700;margin-top:6px;">${esc(membershipTier(u))}</div>
            <div style="color:var(--muted);font-size:12.5px;margin-top:3px;">Favori Şube: ${esc(u.favoriteBranch || "-")}</div>
          </div>
          <div>
            <div style="color:var(--muted);font-size:12.5px;">Sadakat Puanı</div>
            <div style="font-size:26px;font-weight:800;color:var(--accent);">${u.points} ★</div>
            <div class="progress-track"><div class="progress-fill" style="width:${pct}%;"></div></div>
            <div style="color:var(--muted);font-size:12px;">Ücretsiz kahveye ${toNext} puan kaldı</div>
          </div>
        </div>

        <div class="card">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;flex-wrap:wrap;gap:8px;">
            <span style="font-size:15.5px;font-weight:800;">Kişisel Sipariş Geçmişi</span>
            <span style="color:var(--muted);font-size:12.5px;">Toplam ${myOrders.length} sipariş • Kişiye Özel Kalıcı Kayıt</span>
          </div>

          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>No</th>
                  <th>Ürünler</th>
                  <th>Şube</th>
                  <th>Tutar</th>
                  <th>Ödeme</th>
                  <th>Durum</th>
                  <th>Tarih</th>
                </tr>
              </thead>
              <tbody>
                ${myOrders.length === 0 ? `
                  <tr><td colspan="7" style="text-align:center;color:var(--muted);padding:24px;">Henüz kayıtlı siparişiniz bulunmuyor.</td></tr>
                ` : myOrders.map((o) => {
                  const st = ORDER_STATUS[o.status] || ORDER_STATUS.DELIVERED;
                  return `
                    <tr>
                      <td><b>#${o.number}</b></td>
                      <td>${esc(orderDetailedItems(o))}</td>
                      <td>${esc(o.branch || "-")}</td>
                      <td><b>${money(o.total)}</b></td>
                      <td>${esc(o.paymentName)}</td>
                      <td><span class="tag-chip">${esc(st.label)}</span></td>
                      <td style="color:var(--muted);white-space:nowrap;">${esc(displayDate(o.createdAt))}</td>
                    </tr>
                  `;
                }).join("")}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    `;
  }

  function renderSettingsPage() {
    return `
      <div>
        <div class="page-title">Ayarlar</div>
        <div class="card" style="display:flex;flex-direction:column;gap:20px;max-width:720px;">
          <div>
            <div class="section-title">Şube</div>
            <select id="settings-branch" style="max-width:340px;">
              ${BRANCHES.map((b) => `<option value="${esc(b)}" ${b === state.settings.branch ? "selected" : ""}>${esc(b)}</option>`).join("")}
            </select>
          </div>

          <div>
            <div class="section-title">Bildirimler</div>
            <label style="display:inline-flex;align-items:center;gap:8px;cursor:pointer;">
              <input type="checkbox" id="settings-notif" ${state.settings.notifications ? "checked" : ""} />
              Sipariş durumu değiştiğinde bildirim göster
            </label>
          </div>

          <div>
            <div class="section-title">Barista Simülasyonu</div>
            <label style="display:inline-flex;align-items:center;gap:8px;cursor:pointer;margin-bottom:8px;">
              <input type="checkbox" id="settings-auto" ${state.settings.autoBarista ? "checked" : ""} />
              Siparişleri otomatik ilerlet (demo)
            </label>
            <div style="color:var(--muted);font-size:12.5px;margin-bottom:4px;">Adım aralığı: <b id="speed-val">${state.settings.baristaSeconds}</b> sn</div>
            <input type="range" id="settings-speed" min="3" max="30" value="${state.settings.baristaSeconds}" style="max-width:280px;accent-color:var(--accent);" />
          </div>

          <div>
            <div class="section-title">Sepet & Veri Yönetimi</div>
            <div style="display:flex;gap:10px;flex-wrap:wrap;">
              <button class="btn btn-danger" id="settings-clear-cart">Sepeti Temizle</button>
              <button class="btn btn-secondary" id="settings-export-users">⬇ users.json İndir</button>
              <button class="btn btn-secondary" id="settings-export-orders">⬇ orders.json İndir</button>
            </div>
          </div>

          <div>
            <div class="section-title">Masaüstü Sürümü & Hakkında</div>
            <p style="color:var(--muted);font-size:13px;margin-bottom:10px;">
              Coffee Java v1.0 — Java 21, Swing &amp; FlatLaf + GitHub Pages Web Sürümü<br/>
              Tasarım desenleri: Builder, Decorator, Factory, Strategy, Observer, Singleton, State<br/>
              İndirim kodları: <b>COFFEEJAVA10</b>, <b>OGRENCI15</b>, <b>HOSGELDIN25</b>
            </p>
            ${downloadDesktopJarButton()}
          </div>
        </div>
      </div>
    `;
  }

  // --- Modallar (Kart Ödeme & Profil Düzenleme) ---
  function openCardModal(amount, onApproved) {
    const modalRoot = document.getElementById("modal-root");
    modalRoot.innerHTML = `
      <div class="modal-backdrop" id="card-modal-bg">
        <div class="modal-card">
          <div style="font-size:18px;font-weight:800;margin-bottom:6px;">💳 Kart ile Ödeme</div>
          <p style="color:var(--muted);font-size:13px;margin-bottom:14px;">Ödenecek Tutar: <b style="color:var(--accent);">${money(amount)}</b></p>
          <div class="field-group">
            <label class="field-label">Kart Numarası (Luhn Doğrulamalı)</label>
            <input type="text" id="card-num-input" value="4242 4242 4242 4242" placeholder="4242 4242 4242 4242" />
          </div>
          <div class="grid-2">
            <div class="field-group">
              <label class="field-label">Son Kullanma</label>
              <input type="text" id="card-exp-input" value="12/28" placeholder="AA/YY" />
            </div>
            <div class="field-group">
              <label class="field-label">CVV</label>
              <input type="password" id="card-cvv-input" value="123" placeholder="123" />
            </div>
          </div>
          <div class="form-error" id="card-err"></div>
          <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:8px;">
            <button class="btn btn-secondary" id="card-cancel-btn">Vazgeç</button>
            <button class="btn btn-primary" id="card-confirm-btn">Ödemeyi Onayla</button>
          </div>
        </div>
      </div>
    `;
    document.getElementById("card-cancel-btn").onclick = () => { modalRoot.innerHTML = ""; };
    document.getElementById("card-confirm-btn").onclick = () => {
      const num = document.getElementById("card-num-input").value;
      if (!isValidCardLuhn(num)) {
        document.getElementById("card-err").textContent = "Geçersiz kart numarası (Luhn kontrolü başarısız).";
        return;
      }
      modalRoot.innerHTML = "";
      onApproved();
    };
  }

  function openEditProfileModal() {
    const u = state.currentUser;
    const modalRoot = document.getElementById("modal-root");
    modalRoot.innerHTML = `
      <div class="modal-backdrop">
        <div class="modal-card">
          <div style="font-size:18px;font-weight:800;margin-bottom:12px;">Profil Bilgilerini Düzenle</div>
          <div class="field-group">
            <label class="field-label">Ad Soyad</label>
            <input type="text" id="edit-name" value="${esc(u.name)}" />
          </div>
          <div class="field-group">
            <label class="field-label">Telefon Numarası</label>
            <input type="tel" id="edit-phone" value="${esc(u.phone || "")}" />
          </div>
          <div class="field-group">
            <label class="field-label">Favori Şube</label>
            <select id="edit-branch">
              ${BRANCHES.map((b) => `<option value="${esc(b)}" ${b === u.favoriteBranch ? "selected" : ""}>${esc(b)}</option>`).join("")}
            </select>
          </div>
          <div class="field-group">
            <label class="field-label">Yeni Şifre (değiştirmek istemiyorsanız boş bırakın)</label>
            <input type="password" id="edit-pass" placeholder="En az 6 karakter" />
          </div>
          <div class="form-error" id="edit-err"></div>
          <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:8px;">
            <button class="btn btn-secondary" id="edit-cancel">İptal</button>
            <button class="btn btn-primary" id="edit-save">Kaydet</button>
          </div>
        </div>
      </div>
    `;
    document.getElementById("edit-cancel").onclick = () => { modalRoot.innerHTML = ""; };
    document.getElementById("edit-save").onclick = () => {
      const name = document.getElementById("edit-name").value.trim();
      const phone = document.getElementById("edit-phone").value.trim();
      const branch = document.getElementById("edit-branch").value;
      const pass = document.getElementById("edit-pass").value;
      if (name.length < 2) {
        document.getElementById("edit-err").textContent = "Ad Soyad en az 2 karakter olmalıdır.";
        return;
      }
      if (pass && pass.length < 6) {
        document.getElementById("edit-err").textContent = "Yeni şifre en az 6 karakter olmalıdır.";
        return;
      }
      u.name = name;
      u.phone = phone;
      u.favoriteBranch = branch;
      state.settings.branch = branch;
      if (pass) u.passwordHash = sha256(pass);
      saveUsersStore();
      saveSettings();
      modalRoot.innerHTML = "";
      toast("Profil güncellendi", "Bilgileriniz kalıcı olarak kaydedildi.");
      render();
    };
  }

  // --- Olay Bağlayıcılar ---
  function bindAuthEvents() {
    document.querySelectorAll("[data-auth-tab]").forEach((btn) => {
      btn.onclick = () => {
        state.authTab = btn.dataset.authTab;
        state.authError = "";
        render();
      };
    });

    document.querySelectorAll("[data-demo]").forEach((btn) => {
      btn.onclick = () => performLogin(btn.dataset.demo, "123456", true);
    });

    const loginForm = document.getElementById("login-form");
    if (loginForm) {
      loginForm.onsubmit = (e) => {
        e.preventDefault();
        performLogin(
          document.getElementById("login-email").value,
          document.getElementById("login-password").value,
          document.getElementById("login-remember").checked
        );
      };
    }

    const regForm = document.getElementById("register-form");
    if (regForm) {
      regForm.onsubmit = (e) => {
        e.preventDefault();
        performRegister();
      };
    }
  }

  function performLogin(email, password, remember) {
    const norm = String(email || "").trim().toLowerCase();
    const user = state.usersStore.users.find((u) => u.email.trim().toLowerCase() === norm);
    const hashed = sha256(password || "");
    if (!user || (user.passwordHash !== hashed && user.passwordHash !== password)) {
      state.authError = "E-posta adresi veya şifre hatalı.";
      render();
      return;
    }
    user.passwordHash = hashed;
    state.usersStore.lastRememberedEmail = remember ? user.email : "";
    saveUsersStore();

    state.currentUser = user;
    saveSession();
    ensureUserOrderBucket(user.id);
    if (user.favoriteBranch && BRANCHES.includes(user.favoriteBranch)) {
      state.settings.branch = user.favoriteBranch;
      saveSettings();
    }
    state.authError = "";
    state.page = canAccessBaristaPanel(user) ? "BARISTA" : "MENU";
    render();
    toast(`Hoş geldiniz, ${user.name}!`, `${membershipTier(user)} • Puan: ${user.points} ★`);
  }

  function nextUsrId() {
    let max = 1000;
    state.usersStore.users.forEach((u) => {
      if (u.id && u.id.toUpperCase().startsWith("USR-")) {
        const n = parseInt(u.id.slice(4), 10);
        if (!isNaN(n) && n > max) max = n;
      }
    });
    return `USR-${max + 1}`;
  }

  function performRegister() {
    const name = document.getElementById("reg-name").value.trim();
    const email = document.getElementById("reg-email").value.trim().toLowerCase();
    const phone = document.getElementById("reg-phone").value.trim();
    const branch = document.getElementById("reg-branch").value;
    const pass = document.getElementById("reg-password").value;
    const confirm = document.getElementById("reg-confirm").value;

    if (name.length < 2) { state.authError = "Ad Soyad en az 2 karakter olmalıdır."; render(); return; }
    if (!/^[^@\s]+@[^@\s]+\.[^@\s]{2,}$/.test(email)) { state.authError = "Lütfen geçerli bir e-posta adresi girin."; render(); return; }
    if (state.usersStore.users.some((u) => u.email.toLowerCase() === email)) { state.authError = "Bu e-posta adresi ile kayıtlı kullanıcı zaten mevcut."; render(); return; }
    if (pass.length < 6) { state.authError = "Şifre en az 6 karakter olmalıdır."; render(); return; }
    if (pass !== confirm) { state.authError = "Girilen şifreler birbiriyle eşleşmiyor."; render(); return; }

    const created = {
      id: nextUsrId(),
      name,
      email,
      phone,
      passwordHash: sha256(pass),
      role: "CUSTOMER",
      points: WELCOME_POINTS,
      favoriteBranch: branch,
      avatar: "",
      createdAt: nowTimestamp()
    };
    state.usersStore.users.push(created);
    state.usersStore.lastRememberedEmail = created.email;
    saveUsersStore();
    ensureUserOrderBucket(created.id);

    state.currentUser = created;
    saveSession();
    state.settings.branch = branch;
    saveSettings();
    state.authError = "";
    state.page = "MENU";
    render();
    toast("Kayıt başarılı!", `+${WELCOME_POINTS} ★ hoş geldin puanı kazandınız.`);
  }

  function finalizeOrderPayment(paymentName, multiplier) {
    const totals = cartTotals();
    const u = state.currentUser;
    const earned = Math.floor(totals.total / 10) * multiplier;
    u.points += earned;
    saveUsersStore();

    const num = state.ordersStore.nextOrderNumber++;
    const record = {
      number: num,
      userId: u.id,
      customerName: u.name,
      customerEmail: u.email,
      branch: state.settings.branch,
      paymentName,
      total: totals.total,
      status: "RECEIVED",
      createdAt: nowTimestamp(),
      items: state.cart.map((ci) => {
        const item = menuById(ci.config.itemId);
        const syrups = {};
        Object.entries(ci.config.syrups || {}).forEach(([k, v]) => { if (v > 0) syrups[k] = v; });
        return {
          itemId: item.id,
          itemName: item.name,
          quantity: ci.quantity,
          size: ci.config.size,
          milk: ci.config.milk,
          shots: ci.config.shots,
          syrups,
          sweetness: ci.config.sweetness,
          extras: [...(ci.config.extras || [])]
        };
      })
    };

    ensureUserOrderBucket(u.id);
    state.ordersStore.ordersByUser[u.id.toUpperCase()].push(record);
    saveOrdersStore();

    state.cart = [];
    state.discount = null;
    state.discountMessage = "";
    toast(`Sipariş #${num} alındı!`, `${paymentName} ile ödendi • +${earned} ★ puan kazandınız!`);
    go("TRACKING");
  }

  function bindAppEvents() {
    document.querySelectorAll("[data-nav]").forEach((el) => {
      el.onclick = () => go(el.dataset.nav);
    });

    const logoutFn = () => {
      state.currentUser = null;
      state.cart = [];
      state.discount = null;
      saveSession();
      render();
    };
    const logoutBtn = document.getElementById("logout-btn");
    if (logoutBtn) logoutBtn.onclick = logoutFn;
    const profLogout = document.getElementById("profile-logout-btn");
    if (profLogout) profLogout.onclick = logoutFn;

    // Menü filtreleme & arama
    const branchSel = document.getElementById("menu-branch");
    if (branchSel) {
      branchSel.onchange = () => { state.settings.branch = branchSel.value; saveSettings(); };
    }
    const searchInput = document.getElementById("menu-search");
    if (searchInput) {
      searchInput.oninput = () => {
        const pos = searchInput.selectionStart;
        state.menuQuery = searchInput.value;
        render();
        const again = document.getElementById("menu-search");
        if (again) { again.focus(); again.setSelectionRange(pos, pos); }
      };
    }
    document.querySelectorAll("[data-cat]").forEach((btn) => {
      btn.onclick = () => { state.menuCategory = btn.dataset.cat; render(); };
    });

    document.querySelectorAll("[data-quick-add]").forEach((btn) => {
      btn.onclick = (e) => {
        e.stopPropagation();
        const item = menuById(btn.dataset.quickAdd);
        addToCart(defaultConfigFor(item), 1);
      };
    });

    document.querySelectorAll("[data-customize]").forEach((card) => {
      card.onclick = () => {
        const item = menuById(card.dataset.customize);
        state.workshop = { editingCartId: null, config: defaultConfigFor(item), quantity: 1 };
        go("CUSTOMIZE");
      };
    });

    // Sepet butonları
    document.querySelectorAll("[data-cart-inc]").forEach((b) => {
      b.onclick = () => {
        const ci = state.cart.find((x) => x.id === b.dataset.cartInc);
        if (ci) { ci.quantity++; render(); }
      };
    });
    document.querySelectorAll("[data-cart-dec]").forEach((b) => {
      b.onclick = () => {
        const idx = state.cart.findIndex((x) => x.id === b.dataset.cartDec);
        if (idx >= 0) {
          if (state.cart[idx].quantity > 1) state.cart[idx].quantity--;
          else state.cart.splice(idx, 1);
          render();
        }
      };
    });
    document.querySelectorAll("[data-cart-del]").forEach((b) => {
      b.onclick = () => {
        state.cart = state.cart.filter((x) => x.id !== b.dataset.cartDel);
        render();
      };
    });
    document.querySelectorAll("[data-cart-edit]").forEach((b) => {
      b.onclick = () => {
        const ci = state.cart.find((x) => x.id === b.dataset.cartEdit);
        if (ci) {
          state.workshop = { editingCartId: ci.id, config: cloneConfig(ci.config), quantity: ci.quantity };
          go("CUSTOMIZE");
        }
      };
    });

    // Özelleştirme Atölyesi kontrolleri
    const cfg = state.workshop.config;
    document.querySelectorAll("[data-ws-size]").forEach((b) => {
      b.onclick = () => { cfg.size = b.dataset.wsSize; render(); };
    });
    document.querySelectorAll("[data-ws-milk]").forEach((b) => {
      b.onclick = () => { cfg.milk = b.dataset.wsMilk; render(); };
    });
    document.querySelectorAll("[data-ws-shot]").forEach((b) => {
      b.onclick = () => {
        cfg.shots = Math.max(1, Math.min(4, cfg.shots + parseInt(b.dataset.wsShot, 10)));
        render();
      };
    });
    document.querySelectorAll("[data-ws-syrup]").forEach((b) => {
      b.onclick = () => {
        const k = b.dataset.wsSyrup;
        const d = parseInt(b.dataset.delta, 10);
        cfg.syrups[k] = Math.max(0, Math.min(4, (cfg.syrups[k] || 0) + d));
        render();
      };
    });
    document.querySelectorAll("[data-ws-sweet]").forEach((b) => {
      b.onclick = () => { cfg.sweetness = b.dataset.wsSweet; render(); };
    });
    document.querySelectorAll("[data-ws-extra]").forEach((b) => {
      b.onclick = () => {
        const ex = b.dataset.wsExtra;
        const idx = cfg.extras.indexOf(ex);
        if (idx >= 0) cfg.extras.splice(idx, 1);
        else cfg.extras.push(ex);
        render();
      };
    });
    document.querySelectorAll("[data-ws-qty]").forEach((b) => {
      b.onclick = () => {
        state.workshop.quantity = Math.max(1, Math.min(20, state.workshop.quantity + parseInt(b.dataset.wsQty, 10)));
        render();
      };
    });
    const commitBtn = document.getElementById("ws-commit-btn");
    if (commitBtn) {
      commitBtn.onclick = () => {
        if (state.workshop.editingCartId) {
          const target = state.cart.find((x) => x.id === state.workshop.editingCartId);
          if (target) {
            target.config = cloneConfig(cfg);
            target.quantity = state.workshop.quantity;
          }
          toast("Güncellendi", "Sepetteki kahveniz güncellendi.");
          go("CHECKOUT");
        } else {
          addToCart(cfg, state.workshop.quantity);
          go("MENU");
        }
      };
    }

    // Ödeme & İndirim
    const applyBtn = document.getElementById("apply-discount-btn");
    if (applyBtn) {
      applyBtn.onclick = () => {
        const raw = document.getElementById("discount-input").value.trim().toUpperCase();
        if (!raw) {
          state.discount = null;
          state.discountMessage = "";
          render();
          return;
        }
        const d = DISCOUNTS[raw];
        if (d) {
          state.discount = d;
          state.discountValid = true;
          state.discountMessage = `✓ ${d.code} uygulandı: ${d.desc}`;
        } else {
          state.discount = null;
          state.discountValid = false;
          state.discountMessage = "Geçersiz indirim kodu.";
        }
        render();
      };
    }
    document.querySelectorAll("[data-pay-method]").forEach((b) => {
      b.onclick = () => { state.paymentMethod = b.dataset.payMethod; render(); };
    });
    const payBtn = document.getElementById("complete-pay-btn");
    if (payBtn) {
      payBtn.onclick = () => {
        if (!state.cart.length) return;
        const totals = cartTotals();
        if (state.paymentMethod === "CASH") {
          finalizeOrderPayment("Nakit (Kasada)", 1);
        } else if (state.paymentMethod === "QR") {
          finalizeOrderPayment("Coffee Java Pay / QR", 2);
        } else {
          openCardModal(totals.total, () => finalizeOrderPayment("Kredi / Banka Kartı", 1));
        }
      };
    }

    // Barista sipariş ilerletme
    document.querySelectorAll("[data-advance-order]").forEach((b) => {
      b.onclick = () => advanceOrder(parseInt(b.dataset.advanceOrder, 10));
    });
    const baristaAuto = document.getElementById("barista-auto-toggle");
    if (baristaAuto) {
      baristaAuto.onchange = () => { state.settings.autoBarista = baristaAuto.checked; saveSettings(); };
    }

    // Profil & Ayarlar
    const editProfBtn = document.getElementById("edit-profile-btn");
    if (editProfBtn) editProfBtn.onclick = openEditProfileModal;
    const expOrdersBtn = document.getElementById("export-orders-btn");
    if (expOrdersBtn) expOrdersBtn.onclick = () => downloadJsonFile("orders.json", state.ordersStore);

    const setBranch = document.getElementById("settings-branch");
    if (setBranch) setBranch.onchange = () => { state.settings.branch = setBranch.value; saveSettings(); };
    const setNotif = document.getElementById("settings-notif");
    if (setNotif) setNotif.onchange = () => { state.settings.notifications = setNotif.checked; saveSettings(); };
    const setAuto = document.getElementById("settings-auto");
    if (setAuto) setAuto.onchange = () => { state.settings.autoBarista = setAuto.checked; saveSettings(); };
    const setSpeed = document.getElementById("settings-speed");
    if (setSpeed) {
      setSpeed.oninput = () => {
        document.getElementById("speed-val").textContent = setSpeed.value;
        state.settings.baristaSeconds = parseInt(setSpeed.value, 10);
        saveSettings();
      };
    }
    const clrCart = document.getElementById("settings-clear-cart");
    if (clrCart) clrCart.onclick = () => { state.cart = []; toast("Sepet temizlendi", ""); render(); };
    const expU = document.getElementById("settings-export-users");
    if (expU) expU.onclick = () => downloadJsonFile("users.json", state.usersStore);
    const expO = document.getElementById("settings-export-orders");
    if (expO) expO.onclick = () => downloadJsonFile("orders.json", state.ordersStore);
  }

  // --- Başlangıç Yüklemesi (localStorage -> ./data/*.json -> yerleşik yedek) ---
  async function loadInitialStores() {
    try {
      const savedSettings = localStorage.getItem(STORAGE_KEYS.SETTINGS);
      if (savedSettings) Object.assign(state.settings, JSON.parse(savedSettings));
    } catch (_) {}

    let usersLoaded = null;
    let ordersLoaded = null;

    try {
      const rawU = localStorage.getItem(STORAGE_KEYS.USERS);
      if (rawU) usersLoaded = JSON.parse(rawU);
    } catch (_) {}

    if (!usersLoaded || !Array.isArray(usersLoaded.users)) {
      try {
        const resp = await fetch("./data/users.json", { cache: "no-store" });
        if (resp.ok) usersLoaded = await resp.json();
      } catch (_) {}
    }
    state.usersStore = (usersLoaded && Array.isArray(usersLoaded.users))
      ? usersLoaded
      : JSON.parse(JSON.stringify(DEFAULT_USERS_STORE));
    saveUsersStore();

    try {
      const rawO = localStorage.getItem(STORAGE_KEYS.ORDERS);
      if (rawO) ordersLoaded = JSON.parse(rawO);
    } catch (_) {}

    if (!ordersLoaded || !ordersLoaded.ordersByUser) {
      try {
        const resp = await fetch("./data/orders.json", { cache: "no-store" });
        if (resp.ok) ordersLoaded = await resp.json();
      } catch (_) {}
    }
    state.ordersStore = (ordersLoaded && ordersLoaded.ordersByUser)
      ? ordersLoaded
      : JSON.parse(JSON.stringify(DEFAULT_ORDERS_STORE));
    saveOrdersStore();

    // Açık oturum varsa geri yükle (sayfa yenilense bile açık kalsın)
    const sessionUid = localStorage.getItem(STORAGE_KEYS.SESSION);
    if (sessionUid) {
      const found = state.usersStore.users.find((u) => u.id === sessionUid);
      if (found) {
        state.currentUser = found;
        state.page = canAccessBaristaPanel(found) ? "BARISTA" : "MENU";
      }
    }

    render();

    // Otomatik barista simülasyon zamanlayıcısı
    setInterval(() => {
      if (!state.currentUser || !state.settings.autoBarista) {
        state.baristaTick = 0;
        return;
      }
      state.baristaTick++;
      if (state.baristaTick >= state.settings.baristaSeconds) {
        state.baristaTick = 0;
        const oldest = activeQueueOrders()[0];
        if (oldest) advanceOrder(oldest.number);
      }
    }, 1000);
  }

  loadInitialStores();
})();
