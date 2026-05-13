# Kutira-Kushala — Micro-Factory Showcase 🏡🧺

An Android app that turns invisible cottage industries (basket weaving, agarbatti rolling, papad making, etc.) into discoverable **business entities** with verified production capacity for bulk buyers.

---

## ✨ Features

- 🔐 **Email/Password Authentication** (Firebase Auth)
- 🏭 **Business Profile**: Photo of family/team, skill area, location
- 📦 **Product Catalog**: List items with photos, wholesale prices, min order
- ⚡ **Capacity Meter**: "Ready for X units this week" — easy manual toggle
- 🔍 **Searchable Directory** with category filter (Food / Craft / Textile / Other)
- 📞 **Direct Connect**: One-tap phone call to the entrepreneur
- 🎨 Clean Material UI with CardViews focused on products

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java |
| Min SDK | 23 (Android 6.0) |
| Target SDK | 34 |
| Database | Firebase Firestore |
| Auth | Firebase Auth |
| Storage | Firebase Storage (team & product photos) |
| Image Loading | Glide 4.16 |
| UI | Material Components, CardView, RecyclerView |

---

## 📂 Project Structure

```
KutiraKushala/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── app/
│   ├── build.gradle
│   ├── google-services.json
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/kutirakushala/
│       │   ├── KutiraApp.java
│       │   ├── activities/
│       │   │   ├── SplashActivity.java
│       │   │   ├── LoginActivity.java
│       │   │   ├── RegisterBusinessActivity.java
│       │   │   ├── MainActivity.java
│       │   │   ├── BusinessDetailActivity.java
│       │   │   ├── AddProductActivity.java
│       │   │   └── EditProfileActivity.java
│       │   ├── fragments/
│       │   │   ├── DirectoryFragment.java
│       │   │   └── MyBusinessFragment.java
│       │   ├── adapters/
│       │   │   ├── BusinessAdapter.java
│       │   │   └── ProductAdapter.java
│       │   ├── models/
│       │   │   ├── Business.java
│       │   │   └── Product.java
│       │   └── utils/
│       │       ├── Constants.java
│       │       └── FirebaseUtil.java
│       └── res/
│           ├── layout/   (12 XML files)
│           ├── drawable/ (icons + backgrounds)
│           ├── values/   (colors, strings, themes)
│           ├── menu/     (bottom_nav_menu.xml)
│           ├── mipmap-* (launcher icons)
│           └── xml/      (backup rules)
```


## 💚 Impact Goals

- **Rural Industrialization** — strengthens the base of India's manufacturing pyramid
- **Women's Empowerment** — most cottage industries are women-led
- **Atmanirbhar Bharat** — encourages local production of daily-use items

---
*Built with ❤️ for India's home-based entrepreneurs.*
