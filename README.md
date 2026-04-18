# Thanks a Latte ☕

An Android coffee ordering app built with Java. Users can browse a menu of coffees and pastries, customize their orders, manage a cart, save favorites, and view order history — all tied to a per-user SQLite database.

---

## Features

- User authentication (Sign Up / Sign In / Logout) with SHA-256 password hashing
- Persistent sessions via SharedPreferences
- Browse Coffee and Pastries menu with search
- Product customization (milk options, add-ons, size for coffee; ice cream, drizzle, fruit toppings for pastries)
- Live price update as options are selected
- Add to cart with full customization details
- Cart persisted to SQLite per user — survives logout/login
- Remove item confirmation dialog when quantity reaches 1
- Favorites saved per user to SQLite
- Order history with order ID, date, items, and total
- Edit profile (name, email, phone, delivery address)
- Settings screen (notifications, dark mode toggle, language, app version)
- Warm coffee-brown color system throughout

---

## Tech Stack

| Layer | Details |
|---|---|
| Language | Java |
| Min SDK | 28 (Android 9) |
| Target SDK | 32 (Android 12) |
| Database | SQLite via SQLiteOpenHelper |
| UI | XML layouts, programmatic views |
| Auth | SHA-256 hashed passwords |

---

## Project Structure

```
app/src/main/
├── java/com/example/myapplication/
│   ├── MainActivity.java          # Login screen
│   ├── SignupActivity.java        # Registration
│   ├── LandingActivity.java       # Splash/onboarding
│   ├── HomeActivity.java          # Menu grid (coffee + pastries)
│   ├── DetailActivity.java        # Product customization + add to cart
│   ├── CartActivity.java          # Cart management + checkout
│   ├── FavoritesActivity.java     # Saved favorites
│   ├── ProfileActivity.java       # User profile menu
│   ├── EditProfileActivity.java   # Edit name, email, phone, address
│   ├── OrderHistoryActivity.java  # Past orders
│   ├── OrderSuccessActivity.java  # Post-order confirmation
│   ├── ThankYouActivity.java      # Thank you screen
│   ├── SettingsActivity.java      # App settings
│   ├── AppDatabase.java           # SQLiteOpenHelper (v3)
│   ├── SessionManager.java        # SharedPreferences session
│   ├── CartManager.java           # Cart CRUD (SQLite, per user)
│   ├── FavoritesManager.java      # Favorites CRUD (SQLite, per user)
│   └── OrderHistoryManager.java   # Order save/load (SQLite, per user)
├── res/
│   ├── layout/                    # XML layouts for all screens
│   ├── drawable/                  # Backgrounds, icons, product images
│   └── values/
│       ├── colors.xml             # Coffee-brown color palette
│       ├── strings.xml
│       └── themes.xml
└── AndroidManifest.xml
```

---

## Database Schema

**users** — `id, fullName, email, password, phone, address`

**cart** — `id, userId, name, size, price, quantity, imageRes`

**favorites** — `id, userId, name, sub, price, imageRes`

**orders** — `id, userId, orderId, date, total, items, timestamp`

---

## Color Palette

| Role | Hex |
|---|---|
| Card / Banner background | `#7B4F2E` |
| Selected tab / CTA buttons | `#6B3F1F` |
| Dialog / confirm backgrounds | `#5A3520` |
| Header / nav bar | `#8B5E3C` |
| Light accent | `#D4A96A` |
| Page background (warm) | `#F5EDE4` |

---

## Setup

1. Clone the repo
2. Open in Android Studio (or build via Gradle)
3. Run on a device/emulator with API 28+
4. No external API keys or network calls required — fully offline

```bash
./gradlew assembleDebug
```
