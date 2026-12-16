# 🏟️ TurfBook — End-to-End Android Turf Booking App

> **Designed in Figma • Built in Kotlin & Jetpack Compose • Automated CI/CD via GitHub Actions**

TurfBook is a native Android application built to streamline sports turf discovery, real-time slot reservations, in-app navigation, and social game invites across Chennai.

---

### 📱 Download & Test the App
* **Latest Android APK:** [Download from GitHub Actions Artifacts](#) *(Update this link once your Actions build finishes)*
* **Figma Design System:** [View Interactive Figma Prototype](#)

---

### ✨ Key Features
* **Path-Based Onboarding:** Tailored entry flows for instant turf booking, finding local pickup games, or exploring nearby venues.
* **Dynamic Slot & Checkout Engine:** Interactive calendar, 2-hour slot selection, dynamic promo code engine (`TURF50` / `TAMBARAM50`), itemized GST breakdown, and simulated UPI confirmation.
* **Digital Turf Pass:** Perforated ticket card with dynamic booking IDs, vector barcode rendering, and a quick-access modal overlay right from the Home dashboard.
* **In-App Live Map & Routing (No External Apps):** Powered by **OpenStreetMap (`osmdroid`)** and **OSRM**, featuring real-world Chennai turf locations (Tambaram, Velachery, Anna Nagar, T. Nagar, OMR), live GPS tracking, road-route polylines, and a Rapido-style draggable bottom sheet.
* **Social Chats & Game Invites:** Segmented toggle for team messaging, unread badges, and one-tap game invites.

---

### 🛠️ Tech Stack & Architecture
* **UI Framework:** Kotlin, Jetpack Compose, Material 3 (Custom Dark-Purple `#231733` Design System)
* **Maps & Routing:** `osmdroid` (OpenStreetMap) + OSRM REST Routing API (`Dispatchers.IO`)
* **Performance Optimizations:** Single `LazyColumn` view hierarchies with stable keys, `@Immutable` UI state models, and lightweight glassmorphic styling for smooth 60fps scrolling.
* **CI/CD Pipeline:** Automated cloud APK compilation using **GitHub Actions** (`./gradlew assembleDebug`).

---

### 📄 License & Usage Terms
**Copyright © 2026 Srivathsan. All Rights Reserved.**  
This repository is made public strictly for **portfolio review and recruitment evaluation**. Please see the [LICENSE](./LICENSE) file for full terms—reproduction, commercial use, or redistribution of the code and UI assets is prohibited without explicit permission.
