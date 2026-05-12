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
│   ├── google-services.json   ← YOU MUST ADD THIS (see Firebase Setup below)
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

---

## 🚀 How to Run (Step-by-Step)

### 1. Open in Android Studio
- Extract the ZIP.
- Open Android Studio → **File → Open** → select the `KutiraKushala` folder.
- Wait for Gradle sync. (If it asks to upgrade Gradle, accept.)

### 2. Set up Firebase (MANDATORY — app needs this)
1. Go to https://console.firebase.google.com/
2. Click **Add Project** → name it `Kutira-Kushala` → continue.
3. Inside the project click the **Android icon** to add an Android app.
4. **Android package name**: `com.example.kutirakushala`  (must match exactly)
5. Download the generated **`google-services.json`** file.
6. Place it inside the `app/` folder (i.e. `KutiraKushala/app/google-services.json`).

### 3. Enable Firebase services
In the Firebase console for your project, enable:
- **Authentication** → Sign-in method → enable **Email/Password**
- **Firestore Database** → Create database → Start in **test mode**
- **Storage** → Get started → Start in **test mode**

(Test mode lets the app read/write freely. Move to proper rules before production.)

### 4. Click **Run ▶️** in Android Studio
- Pick an emulator or a real device with API 23+.
- The app will build and launch.

---

## 👤 First-Time Use

1. **Splash** → **Login** screen.
2. Tap **"New here? Create Account"** to sign up with email + password (≥ 6 chars).
3. Fill in your **Business Profile** (name, owner, skill, location, photo, daily capacity).
4. You land on the **Directory** — your business is now visible to everyone!
5. Tap **My Business** (bottom nav) → **+ Add Product** to populate your catalog.
6. Use **Update Capacity / Profile** to change the capacity meter weekly.
7. Bulk buyers tap any business → tap **📞 Call Owner Now** to dial directly.

---

## ✅ Success Criteria (per problem statement)

| Requirement | Where it lives |
|---|---|
| Capacity Meter easily updatable | `EditProfileActivity` — week capacity field + toggle switch |
| Search filter by Product Category | `DirectoryFragment` — category spinner + search bar |
| Clean UI focused on products | CardView-based list (`item_business_card.xml`, `item_product_card.xml`) |

---

## 🔒 Production Firestore Rules (recommended)

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /businesses/{uid} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.uid == uid;
    }
    match /products/{pid} {
      allow read: if true;
      allow create, update, delete: if request.auth != null
        && request.auth.uid == request.resource.data.businessId;
    }
  }
}
```

---

## 🐛 Troubleshooting

- **`google-services.json` missing error** → re-download from Firebase console.
- **Auth failure** → make sure Email/Password sign-in is enabled in Firebase.
- **Photo upload fails** → check Storage rules are in test mode; the app still saves the business without the photo.
- **Gradle sync fails** → File → Invalidate Caches & Restart.

---

## 💚 Impact Goals

- **Rural Industrialization** — strengthens the base of India's manufacturing pyramid
- **Women's Empowerment** — most cottage industries are women-led
- **Atmanirbhar Bharat** — encourages local production of daily-use items

---
*Built with ❤️ for India's home-based entrepreneurs.*
