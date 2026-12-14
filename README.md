# LaundryGo — Smart Laundry Pickup and Delivery Application

> **Android Development Semester Project (5th Semester)**  
> **Department / University:** Shifa Tameer-e-Milat University  
> **Submitted To:** Sr. Shaban Qabil  

LaundryGo is a native Android application built with **Java**, **XML**, **Firebase Authentication**, and **Cloud Firestore** to simplify laundry booking, pickup/delivery scheduling, and order management.

---

## Team Members & Module Ownership

| Member | Assigned Module | Status |
| :--- | :--- | :--- |
| **Maheen Malik** (Member 1) | UI Design, Theme, Splash, Welcome, Login, Registration, Firebase Auth, Customer Dashboard, Profile & Edit Profile, Navigation, Validation | **Completed** |
| **Ume Habiba** (Member 2) | Laundry Services & Booking (M2) | **Completed** |
| **Waseem Amin** (Member 3) | Order Tracking & History (M3) | **Completed** |
| **Hasan Rashid** (Member 4) | Admin Panel, Notifications & Integration (M4) | **Completed** |

*(See [TEAM_INTEGRATION_GUIDE.md](TEAM_INTEGRATION_GUIDE.md) for exact module boundaries and integration hooks.)*

---

## Tech Stack

- **Language:** Java (source/target compatibility: Java 17)
- **UI:** Android XML, Material Components (`1.12.0`), ViewBinding, ConstraintLayout, RecyclerView, SwipeRefreshLayout
- **Backend:** Firebase Authentication (Email/Password), Firebase Cloud Firestore (`firebase-bom:33.7.0`)
- **Build System:** Gradle (`8.7`), Android Gradle Plugin (`8.5.2`)
- **SDK Targets:** `minSdk 24` · `targetSdk 34` · `compileSdk 34`

---

## Official Color Palette

| Role | Color Name | Hex |
| :--- | :--- | :--- |
| **Primary** | Deep Teal | `#087E8B` |
| **Secondary** | Soft Turquoise | `#55C6C0` |
| **Background** | Light Cool Gray | `#F5F7F8` |
| **Cards / Surfaces** | Pure White | `#FFFFFF` |
| **Text** | Dark Slate Blue | `#263746` |

---

## Implemented Features (Member 1)

- **Branded Splash Screen (`SplashActivity`):** Deep Teal branded launch screen with Firebase session check and automatic routing to Dashboard or Welcome screen.
- **Welcome Screen (`WelcomeActivity`):** Clean onboarding introduction with **Get Started** (Register) and **Login** actions.
- **Authentication (`LoginActivity`, `RegisterActivity`):**
  - Email/Password login and registration with Firebase Authentication.
  - Password visibility toggles, Forgot Password reset email flow, loading indicators, and user-friendly error mapping (`FirebaseErrorMapper`).
  - Automatic Firestore profile creation (`users/{uid}`) upon registration — plain-text passwords are never stored in Firestore.
- **Customer Dashboard (`DashboardActivity`):**
  - Time-of-day personalized greeting and customer avatar initials shortcut.
  - 2×2 Quick Actions grid (`Book Laundry`, `Track Order`, `Order History`, `Profile`).
  - Real-time Firestore order summary & recent orders `RecyclerView` with a clean empty state when no orders exist.
  - Bottom Navigation (`Home`, `Services`, `Orders`, `Profile`) and pull-to-refresh.
- **Customer Profile & Editing (`ProfileActivity`, `EditProfileActivity`):**
  - Loads customer details (`fullName`, `email`, `phone`, `address`) from Firestore.
  - Supports updating Full Name, Phone Number, and Address with full input validation, plus Change Password and Logout confirmation.
- **Input Validation (`ValidationUtils`):** Pure Java validation for names, emails, phone numbers (7–15 digits), strong passwords (6+ chars with letter & number), and password confirmation, covered by unit tests in `ValidationUtilsTest`.

---

## Project Architecture

```text
app/src/main/java/com/laundrygo/
├── LaundryGoApp.java                 # Safe Firebase initialization
├── activities/
│   ├── SplashActivity.java           # Branded splash + session routing
│   └── WelcomeActivity.java          # Onboarding screen
├── authentication/
│   ├── LoginActivity.java            # Email/password login + reset password
│   └── RegisterActivity.java         # Account creation + Firestore profile
├── dashboard/
│   └── DashboardActivity.java        # Customer home dashboard
├── profile/
│   ├── ProfileActivity.java          # View profile, change password, logout
│   └── EditProfileActivity.java      # Update name, phone, address
├── models/
│   ├── User.java                     # users/{uid}
│   ├── LaundryService.java           # services/{serviceId} (Member 2 & 4)
│   ├── Order.java                    # orders/{orderId} (Member 2, 3 & 4)
│   └── AppNotification.java          # notifications/{id} (Member 4)
├── repositories/
│   ├── AuthRepository.java           # Firebase Auth operations
│   ├── UserRepository.java           # Firestore users CRUD
│   └── OrderSummaryRepository.java   # Dashboard read-only order summary
├── adapters/
│   └── RecentOrderAdapter.java       # Dashboard recent orders adapter
└── utils/
    ├── Constants.java                # Collection names, roles, order statuses
    ├── ValidationUtils.java          # Pure Java input validation
    ├── FirebaseErrorMapper.java      # User-friendly Firebase error messages
    ├── NavigationHelper.java         # Centralized navigation & bottom nav
    └── ModulePlaceholderActivity.java# Integration placeholder for M2/M3/M4
```

---

## Firestore Database Structure

| Collection | Document Key | Purpose |
| :--- | :--- | :--- |
| `users` | `{uid}` | Customer & admin profiles (`uid`, `fullName`, `email`, `phone`, `address`, `role`, `createdAt`, `updatedAt`) |
| `services` | `{serviceId}` | Laundry services and pricing (`name`, `description`, `pricePerKg`, `active`) |
| `orders` | `{orderId}` | Customer bookings, pickup/delivery dates, cost, and status |
| `notifications` | `{notificationId}` | Order status update alerts for customers |

---

## Getting Started

1. **Clone the repository:**
   ```bash
   git clone https://github.com/bscs-24f-0234-cmyk/LaundryGo.git
   ```
2. **Open in Android Studio:**
   - Open **Android Studio** → **File > Open** → select the `LaundryGo` folder.
3. **Firebase Configuration:**
   - Ensure `app/google-services.json` is present (already configured for `com.laundrygo`, or follow [FIREBASE_SETUP.md](FIREBASE_SETUP.md) to connect your own Firebase project).
   - Enable **Email/Password** in Firebase Authentication and create a **Cloud Firestore** database.
4. **Sync & Run:**
   - Click **File > Sync Project with Gradle Files**.
   - Run on an Android Emulator or physical device (API 24+), or build an APK via **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

---

## Documentation

- [FIREBASE_SETUP.md](FIREBASE_SETUP.md) — Step-by-step Firebase setup and Firestore Security Rules.
- [TEAM_INTEGRATION_GUIDE.md](TEAM_INTEGRATION_GUIDE.md) — Module boundaries and integration guide for Members 2, 3, and 4.
