# LaundryGo – Team Integration Guide (Members 1–4)

This document defines the module boundaries, shared Firebase schema, and integration points so all four group members can work cleanly without breaking each other's code.

---

## Module Ownership

| Member | Assigned Module | Status |
| :--- | :--- | :--- |
| **Member 1 (Hasan Imran)** | UI Design, Theme, Splash, Welcome, Login, Registration, Firebase Auth, Customer Dashboard, Customer Profile, Edit Profile, Navigation, Validation | **Completed** (pending live Firebase project credentials) |
| **Member 2** | Laundry Services screen, service/price retrieval from Firestore, quantity & cost calculation, pickup/delivery scheduling, Order Summary, booking submission | **Ready for Integration** (model & nav hooks prepared) |
| **Member 3** | Firestore order operations, unique Order ID generation, Order Tracking screen, Order History screen, real-time status updates | **Ready for Integration** (model & nav hooks prepared) |
| **Member 4** | Admin Login & access control, Admin Dashboard, Manage Orders, Update Order Status, Service/Price Management, Notifications, Final Integration | **Ready for Integration** (model & nav hooks prepared) |

---

## Shared Firestore Collections (`Constants.java`)

1. **`users/{uid}`** (Owned by Member 1, model: `com.laundrygo.models.User`)
   - `uid` (String, matches Firebase Auth UID)
   - `fullName` (String)
   - `email` (String)
   - `phone` (String)
   - `address` (String)
   - `role` (`"customer"` or `"admin"`)
   - `createdAt` (long epoch ms)
   - `updatedAt` (long epoch ms)
   - *Rule:* Never store plain-text passwords in Firestore.

2. **`services/{serviceId}`** (Owned by Member 2 & Member 4, model: `com.laundrygo.models.LaundryService`)
   - `serviceId`, `name`, `description`, `pricePerKg`, `active`

3. **`orders/{orderId}`** (Created by Member 2, tracked by Member 3, managed by Member 4, summarized on Dashboard by Member 1; model: `com.laundrygo.models.Order`)
   - `orderId`, `customerId`, `customerName`, `serviceSummary`, `pickupAddress`, `pickupDate`, `deliveryDate`, `estimatedCost`, `status`, `createdAt`, `updatedAt`
   - Standard status strings are defined in `Constants.STATUS_*`:
     `Pending`, `Picked Up`, `Washing`, `Ironing`, `Ready for Delivery`, `Out for Delivery`, `Delivered`.

4. **`notifications/{notificationId}`** (Owned by Member 4, model: `com.laundrygo.models.AppNotification`)
   - `notificationId`, `userId`, `orderId`, `title`, `message`, `read`, `createdAt`

---

## How Members 2, 3, and 4 Plug Into Member 1's Foundation

### Member 2 (Services & Booking)
- Create your activities under `com.laundrygo.services` / `com.laundrygo.booking`.
- Update `NavigationHelper.handleBottomNavSelection` (`R.id.nav_services`) and `DashboardActivity` (`cardBookLaundry` / `btnHeroBookNow`) to launch your `ServicesActivity` instead of `ModulePlaceholderActivity`.

### Member 3 (Order Tracking & History)
- Create your activities under `com.laundrygo.orders`.
- Update `NavigationHelper.handleBottomNavSelection` (`R.id.nav_orders`) and `DashboardActivity` (`cardTrackOrder`, `cardOrderHistory`) to launch your activities.
- Member 1's `OrderSummaryRepository` already queries `orders` where `customerId == uid` ordered by `createdAt DESC`. Once Member 2 writes orders with those fields, Member 1's Dashboard will automatically show the real active order count and recent orders list.

### Member 4 (Admin Panel & Notifications)
- Create your activities under `com.laundrygo.admin` and `com.laundrygo.notifications`.
- Update `DashboardActivity` (`btnNotifications`) to launch your `NotificationsActivity`.
- Use `User.getRole()` (`Constants.ROLE_ADMIN`) to verify admin access after Firebase sign-in.
