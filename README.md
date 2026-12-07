# CraveGo — Native Android Food Ordering Application

**CraveGo** is a modern, full-featured native Android food ordering application built as a university final project for the Mobile Application Development course. The application simulates a complete food ordering ecosystem—from user authentication and menu browsing to customized shopping cart management, interactive checkout with custom tips, and order tracking.

---

## 📌 Project Overview

- **Application Name**: CraveGo
- **Platform**: Native Android (API level 24+)
- **Language**: Kotlin
- **Database**: SQLite via Room Database (`androidx.room`)
- **Architecture**: Repository Pattern with ViewBinding & Android Architecture Components

---

## 🚀 Key Features

1. **User Authentication & Session Management**:
   - Secure Registration with Campus Area selection and password matching.
   - **Salted PBKDF2 Password Security**: Hashes user passwords using `PBKDF2WithHmacSHA256` with 10,000 iterations and 128-bit random salts (`pbkdf2:10000:<salt>:<hash>`), with backward compatibility for legacy hashes.
   - Persistent session storage using `SharedPreferences` (`SessionManager`).
2. **Food Menu & Dashboard**:
   - Dynamic Dashboard with user greetings, quick links, and live cart badge counter.
   - Categorized menu browsing (Rice, Noodles, Chicken, Snacks, Drinks, Desserts).
   - Real-time food searching and category filtering.
   - Featured specials carousel and popular items.
3. **Food Detail & Shopping Cart**:
   - Detailed food views with quantity controls (-/+) and special instruction notes.
   - Persistent SQLite Cart system associated with the logged-in user.
   - Real-time subtotal calculation, quantity adjustment, and item removal.
4. **Academic Checkout Form**:
   - **Text Input**: Delivery address and delivery notes.
   - **Password Input**: Security password confirmation before placing an order.
   - **Spinner**: Payment method selection (COD, CravePay E-Wallet, Bank Transfer).
   - **Radio Buttons**: Order Type selection (Delivery vs Pickup) with dynamic delivery fee adjustment (Rp 10.000 for Delivery vs Rp 0 for Pickup).
   - **SeekBar**: Interactive courier tip slider (0% to 20% in 5% steps) with real-time Rupiah calculation.
   - **Checkbox**: Mandatory order review & terms confirmation.
   - **Button**: Place Order button.
5. **Order Tracking & History**:
   - Unique generated order numbers (e.g., `CRV-20261121-8492`).
   - Order Success screen with summary breakdown.
   - Complete Order History for logged-in users with status badges.
   - Itemized Order Details featuring historical price snapshots.
6. **User Profile**:
   - View and update user profile details (phone number, preferred campus area).
   - Secure Logout clearing session memory.

---

## 🛠️ Technology Stack

- **Language**: Kotlin 2.0+
- **Build System**: Gradle 9.5+ with Android Gradle Plugin 9.3+ and KSP
- **Database**: Room Persistence Library (`androidx.room`)
- **UI Architecture**: ViewBinding, ConstraintLayout, Material Design 3 Components, RecyclerView, CardView
- **Asynchronous Execution**: Kotlin Coroutines (`Dispatchers.IO`) & Lifecycle Scope

---

## 🗺️ Application Workflow & Activity Navigation

Navigation uses explicit `Intent` instances and `Intent` extras:

```
SplashActivity
   ├─► LoginActivity ◄──► RegisterActivity
   └─► MainActivity (Dashboard)
          ├─► MenuActivity ──► FoodDetailActivity ──► CartActivity
          ├─► CartActivity ──► CheckoutActivity ──► OrderSuccessActivity ──► OrderDetailActivity
          ├─► OrderHistoryActivity ──► OrderDetailActivity
          └─► ProfileActivity ──► LoginActivity (Logout)
```

---

## 📁 Project Structure

```
com.example.cravego
├── data
│   ├── local
│   │   ├── UserEntity.kt
│   │   ├── FoodEntity.kt
│   │   ├── CartEntity.kt
│   │   ├── OrderEntity.kt
│   │   ├── OrderItemEntity.kt
│   │   ├── CartWithFood.kt
│   │   ├── OrderWithItems.kt
│   │   ├── UserDao.kt
│   │   ├── FoodDao.kt
│   │   ├── CartDao.kt
│   │   ├── OrderDao.kt
│   │   └── CraveGoDatabase.kt
│   ├── repository
│   │   └── CraveGoRepository.kt
│   └── session
│       └── SessionManager.kt
├── ui
│   ├── splash/SplashActivity.kt
│   ├── auth/LoginActivity.kt, RegisterActivity.kt
│   ├── main/MainActivity.kt
│   ├── menu/MenuActivity.kt, FoodAdapter.kt, CategoryAdapter.kt
│   ├── detail/FoodDetailActivity.kt
│   ├── cart/CartActivity.kt, CartAdapter.kt
│   ├── checkout/CheckoutActivity.kt, OrderItemAdapter.kt
│   ├── ordersuccess/OrderSuccessActivity.kt
│   ├── orderhistory/OrderHistoryActivity.kt, OrderHistoryAdapter.kt
│   ├── orderdetail/OrderDetailActivity.kt
│   └── profile/ProfileActivity.kt
└── util
    ├── CurrencyUtils.kt
    └── PasswordUtils.kt
```

---

## 💻 How to Build & Run the Application

1. Open **Android Studio** (2024.1+ recommended).
2. Select **Open an Existing Project** and navigate to the `CRAVEGO` root directory.
3. Android Studio will automatically perform Gradle Sync and generate `local.properties`.
4. Run unit tests using:
   ```bash
   ./gradlew testDebugUnitTest
   ```
5. Select an Android Emulator (API level 24 or higher, e.g., Pixel 8 / 10 API 34+).
6. Click **Run App** (`Shift + F10`) to build and deploy `assembleDebug`.
7. **Demo Credentials**:
   - **Email**: `student@cravego.com`
   - **Password**: `password123`
   - Or register a new account directly inside the app.

---

## 📸 Screenshots Section

*Note: Replace placeholders with actual captured screenshots prior to submission.*

- **Splash Screen**: `[Screenshot Placeholder: Splash Screen]`
- **Login & Register**: `[Screenshot Placeholder: Login Screen]`, `[Screenshot Placeholder: Register Screen]`
- **Dashboard / Home**: `[Screenshot Placeholder: Home Dashboard]`
- **Menu & Food Detail**: `[Screenshot Placeholder: Menu Screen]`, `[Screenshot Placeholder: Food Detail Screen]`
- **Cart & Checkout Form**: `[Screenshot Placeholder: Cart Screen]`, `[Screenshot Placeholder: Checkout Form]`
- **Order Success & History**: `[Screenshot Placeholder: Order Success]`, `[Screenshot Placeholder: Order History]`
- **Profile Screen**: `[Screenshot Placeholder: User Profile]`

---

## 👥 Project Team

- **Member 1**: `[Student Name 1]` - `[Student ID 1]`
- **Member 2**: `[Student Name 2]` - `[Student ID 2]`
- **Member 3**: `[Student Name 3]` - `[Student ID 3]` *(Optional)*

---

## 🔗 Repository Information

- **GitHub Repository**: `[https://github.com/username/CraveGo]` *(Update with actual repository link)*
