# 🍔 FoodHub - Android E-Commerce & Food Ordering App

A modern, responsive food delivery and e-commerce Android application built entirely with **Kotlin** and **Jetpack Compose**, following clean **MVVM Architecture** principles.

---

## 📱 Features

- **User Authentication:** Sign in and sign up flow with email/password validation and persistent session state.
- **Dynamic Catalog & Discovery:** Filter by category chips (Burgers, Pizza, Beverages, etc.), sort by rating/price, and search foods with debounced text query.
- **Interactive Product Details:** Dynamic quantity counter, price recalculation, custom order instructions, and favorite bookmarks.
- **Cart & Order Management:** Reactive cart state, swipe-to-delete items, promo code application, and tax/delivery fee breakdown.
- **Seamless Checkout:** Multi-step delivery address form, payment method selector, validation, and mock order confirmation.
- **Theme Support:** Full support for Material 3 Dynamic Theming with Dark & Light mode.

---

## 🛠️ Tech Stack & Architecture

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
- **Architecture:** Clean Architecture + MVVM (Model-View-ViewModel)
- **State & Concurrency:** StateFlow, SharedFlow, Kotlin Coroutines
- **Navigation:** Navigation Compose
- **Image Loading:** [Coil](https://coil-kt.github.io/coil/)
- **Data Persistence:** DataStore / In-Memory Mock Repository

---

## 📂 Project Structure

```text
app/src/main/java/com/example/foodapp/
├── core/                  # App theme, base components, and utilities
├── data/                  # Mock data sources, DTOs, and repository implementations
├── domain/                # Business logic models and repository interfaces
├── presentation/          # Compose UI screens and ViewModels
│   ├── auth/              # Sign In, Sign Up, and Profile
│   ├── home/              # Catalog, Category filtering, and Search
│   ├── detail/            # Item detail view
│   ├── cart/              # Cart state and item modification
│   └── checkout/          # Checkout and Order Confirmation
└── navigation/            # Navigation graph and destination routes
