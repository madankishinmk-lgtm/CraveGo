# FINAL PROJECT REPORT — CRAVEGO FOOD ORDERING APP

**Course**: Mobile Application Development  
**Project Title**: CraveGo — Native Android Food Ordering Application  
**Target Platform**: Android (API 24+)  
**Language**: Kotlin  
**Database**: SQLite via Room Database (`androidx.room`)  

---

## 1. Executive Summary & Overview

CraveGo is a native Android application designed to provide university students and campus communities with a convenient food ordering platform. The app allows users to browse food categories, search menu items, customize orders with special notes, manage shopping carts, complete checkout using required academic form components, and track order histories.

---

## 2. Problem Statement & Application Objectives

### Problem Statement
On university campuses, long lines at food stalls during peak lunch hours cause delays for students and staff. Existing commercial delivery apps often impose high delivery fees or lack campus-area-specific ordering features.

### Objectives
1. Build a functional native Android food ordering system using Kotlin and traditional XML Views.
2. Demonstrate academic mastery of key Android components:
   - Activities and explicit `Intent` navigation.
   - Complete form UI elements (Text Input, Password Input, Spinner, Radio Button, Checkbox, SeekBar, Button).
   - Local persistent database management using Room (SQLite).
3. Create an intuitive, modern Material 3 interface formatted in Indonesian Rupiah (IDR).

---

## 3. Technology Stack & Architecture

- **Programming Language**: Kotlin 2.0+
- **Persistence**: Room Database (`androidx.room` 2.6+)
- **Architecture**: Repository Pattern with ViewBinding
- **UI Framework**: Material Design 3, ConstraintLayout, RecyclerView, CardView
- **Concurrency**: Kotlin Coroutines (`Dispatchers.IO`) & Lifecycle Scope
- **Session Management**: Android `SharedPreferences`
- **Security**: PBKDF2 Password Hashing with HMAC-SHA256 and 128-bit random salts

---

## 4. Explanation of Application Source Code

The source code is organized following the **Repository Pattern** and **MVC/MVVM-inspired architecture** to separate concerns:

### A. Data Layer (`com.example.cravego.data`)
- **`local/`**: Contains the Room Database setup (`CraveGoDatabase.kt`).
  - **Entities**: Models representing the tables in SQLite (`UserEntity`, `FoodEntity`, `CartEntity`, `OrderEntity`, `OrderItemEntity`). For instance, `OrderItemEntity` stores price snapshots so historical orders remain accurate even if menu prices change.
  - **DAOs**: Data Access Objects (`UserDao`, `FoodDao`, `CartDao`, `OrderDao`) define the SQL queries and database operations (e.g., `SELECT`, `INSERT`, `UPDATE`, `DELETE`).
- **`repository/CraveGoRepository.kt`**: Acts as the single source of truth for data. It abstracts the DAOs, running all database operations asynchronously using Kotlin Coroutines (`Dispatchers.IO`).
- **`session/SessionManager.kt`**: Manages the user's logged-in state using `SharedPreferences`, storing the active user's ID, email, and profile details.

### B. UI Layer (`com.example.cravego.ui`)
Each screen has its own package containing the `Activity` and any associated `RecyclerView` Adapters.
- **`auth/` (`LoginActivity`, `RegisterActivity`)**: Handles user input validation, password hashing/verification, and triggers the `CraveGoRepository` to authenticate or save users.
- **`main/MainActivity.kt`**: The core dashboard. It uses multiple `RecyclerView`s to display categories, featured items, and popular items. It sets up navigation to the Menu, Cart, and Profile.
- **`checkout/CheckoutActivity.kt`**: Integrates all the academic form requirements. It calculates subtotal, handles radio buttons to toggle delivery fees, calculates the tip via a `SeekBar`, verifies the user's password for security, and commits the transaction to the database.
- **`Adapters`**: e.g., `FoodAdapter`, `CartAdapter`, `OrderItemAdapter`. These bind data entities to the UI elements using `LayoutInflater` and update the view dynamically (e.g., updating cart quantities).

### C. Utilities (`com.example.cravego.util`)
- **`PasswordUtils.kt`**: Implements salted PBKDF2 password hashing and verification to ensure secure credential storage.
- **`CurrencyUtils.kt`**: Formats Double and Long values into standard Indonesian Rupiah strings (e.g., `Rp 28.000`).

---

## 5. Academic Requirements Compliance Matrix

| Academic Requirement | Implemented Component / Location | Description |
| :--- | :--- | :--- |
| **Activity & Intent** | 12 Activities (`SplashActivity`, `LoginActivity`, `RegisterActivity`, `MainActivity`, `MenuActivity`, `FoodDetailActivity`, `CartActivity`, `CheckoutActivity`, `OrderSuccessActivity`, `OrderHistoryActivity`, `OrderDetailActivity`, `ProfileActivity`) | Explicit `Intent` navigation passing `Intent` extras between screens. |
| **Text Input** | `etEmail`, `etFullName`, `etPhone`, `etDeliveryAddress`, `etDeliveryNotes`, `etSearch` | `TextInputEditText` & `EditText` with validation. |
| **Password Input** | `etPassword`, `etConfirmPassword`, `etSecurityPassword` | `TextInputLayout` with password toggle & PBKDF2 security verification. |
| **Spinner** | `spinnerCampusArea` (Register/Profile), `spinnerPaymentMethod` (Checkout) | Populated `Spinner` dropdowns. |
| **Checkbox / Radio**| `rbDelivery`/`rbPickup` RadioGroup & `cbTerms`/`cbConfirmOrder` CheckBoxes | Radio buttons adjust order type & fee; Checkboxes enforce terms & review agreements. |
| **SeekBar** | `seekBarTip` in `CheckoutActivity` | Courier tip selector (0% to 20% in 5% increments) with real-time IDR calculation. |
| **Button** | `btnPlaceOrder`, `btnAddToCart`, `btnCheckout`, `btnLogin`, `btnRegister`, `btnLogout` | Functional MaterialButtons across all screens. |
| **Database** | Room Database (`CraveGoDatabase`) | 5 Entities (`UserEntity`, `FoodEntity`, `CartEntity`, `OrderEntity`, `OrderItemEntity`) + DAOs. |

---

## 5. Security & Password Hashing Implementation

To ensure user password security without storing plain text credentials:
- Passwords are hashed using **PBKDF2 with HMAC-SHA256** (`SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")`).
- A 128-bit (16-byte) cryptographically secure random salt is generated per user using `SecureRandom`.
- Hashes are formatted and stored as `pbkdf2:10000:<hexSalt>:<hexHash>`.
- Password verification compares computed derive key bytes against stored hash bytes in constant time.
- Backward compatibility is maintained for legacy plain SHA-256 hashes (`password123` seeded user) to prevent login disruption.

---

## 6. Testing & Validation Results

### A. Automated Unit Tests
Automated unit tests were executed on the host machine using Gradle (`gradlew testDebugUnitTest`). **12 unit tests executed and passed (100% pass rate)**:

1. `testPBKDF2PasswordHashingAndVerification`: Verified PBKDF2 salted hash formatting and verification.
2. `testLegacySha256BackwardCompatibility`: Verified legacy plain SHA-256 hash backward compatibility.
3. `testFormatRupiah`: Verified currency formatting for standard amounts (`Rp 28.000`).
4. `testFormatRupiahZeroAndLargeValues`: Verified formatting for zero (`Rp 0`) and large amounts (`Rp 1.500.000`).
5. `testSubtotalCalculation`: Verified item unit price × quantity sum calculation.
6. `testDeliveryFeeAdjustment`: Verified Delivery fee (Rp 10.000) vs Pickup fee (Rp 0).
7. `testTipPercentageCalculation`: Verified 0%, 5%, 10%, and 20% tip calculations.
8. `testGrandTotalCalculation`: Verified Grand Total = Subtotal + Delivery Fee + Tip Amount.
9. `testPasswordMatching`: Verified password matching validation logic.
10. `testPasswordMinimumLength`: Verified minimum password length enforcement (>= 6 chars).
11. `testEmailBasicValidation`: Verified email format validation logic.
12. `addition_isCorrect`: Standard environment test verification.

*Test Execution Summary*:
```
BUILD SUCCESSFUL
12 passed, 0 skipped, 0 failed
```

### B. Manual Functional Testing Scenarios

| Test Scenario | Steps | Expected Result | Result |
| :--- | :--- | :--- | :--- |
| **User Registration** | Fill register form with valid details and submit | User account created in Room DB, toast displayed | **Pass** |
| **Registration Validation** | Submit registration with empty fields or mismatched passwords | Field error messages displayed, registration blocked | **Pass** |
| **User Login** | Enter `student@cravego.com` / `password123` | Password verified, session saved, opens MainActivity | **Pass** |
| **Menu Browsing & Search** | Type "Chicken" in search bar or tap category chips | Food list filters dynamically | **Pass** |
| **Cart Quantity Controls** | Tap `+` or `-` on food detail or cart items | Quantity and item subtotal update instantly | **Pass** |
| **Checkout Radio Buttons** | Toggle between "Delivery" and "Pickup" | Delivery address hides/shows; Delivery fee toggles between Rp 10.000 and Rp 0 | **Pass** |
| **Checkout Tip SeekBar** | Slide tip SeekBar from 0% to 20% | Tip percentage, tip amount, and Grand Total update in real time | **Pass** |
| **Security Password Confirmation** | Enter correct/incorrect password at checkout | Correct password places order; incorrect password blocks order | **Pass** |
| **Order Placement Transaction** | Submit order with review CheckBox checked | Order & OrderItems saved in Room DB, cart cleared, opens OrderSuccessActivity | **Pass** |
| **Order History & Details** | View Order History and select an order | Order details rendered using stored price snapshots | **Pass** |
| **Profile Editing & Logout** | Update phone number or tap Log Out | Profile saved in DB or session cleared, returning to Login | **Pass** |

---

## 7. Application Screenshots

*Note: Replace placeholders with actual captured screenshots prior to submission.*

- **Splash Screen**: `[Screenshot Placeholder: Splash Screen]`
- **Login & Register**: `[Screenshot Placeholder: Login Screen]`, `[Screenshot Placeholder: Register Screen]`
- **Home Dashboard**: `[Screenshot Placeholder: Home Dashboard]`
- **Menu & Food Detail**: `[Screenshot Placeholder: Menu Screen]`, `[Screenshot Placeholder: Food Detail Screen]`
- **Cart & Checkout Form**: `[Screenshot Placeholder: Cart Screen]`, `[Screenshot Placeholder: Checkout Form]`
- **Order Success & History**: `[Screenshot Placeholder: Order Success]`, `[Screenshot Placeholder: Order History]`
- **Profile Screen**: `[Screenshot Placeholder: User Profile]`

---

## 8. Team Members & Repository Information

- **Member 1**: `[Student Name 1]` - `[Student ID 1]`
- **Member 2**: `[Student Name 2]` - `[Student ID 2]`
- **Member 3**: `[Student Name 3]` - `[Student ID 3]` *(Optional)*

**GitHub Repository**: `[https://github.com/username/CraveGo]` *(Update with actual repository link)*
