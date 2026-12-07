package com.laundrygo.utils;

/**
 * Shared constants across all LaundryGo modules (Members 1–4).
 */
public final class Constants {

    private Constants() {
    }

    // Firestore Collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_SERVICES = "services";
    public static final String COLLECTION_ORDERS = "orders";
    public static final String COLLECTION_NOTIFICATIONS = "notifications";

    // User Roles
    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_ADMIN = "admin";

    // Order Statuses (Shared with Members 2, 3, 4)
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_PICKED_UP = "Picked Up";
    public static final String STATUS_WASHING = "Washing";
    public static final String STATUS_IRONING = "Ironing";
    public static final String STATUS_READY_FOR_DELIVERY = "Ready for Delivery";
    public static final String STATUS_OUT_FOR_DELIVERY = "Out for Delivery";
    public static final String STATUS_DELIVERED = "Delivered";

    // Intent Extras
    public static final String EXTRA_USER_PROFILE = "extra_user_profile";
    public static final String EXTRA_MODULE_OWNER = "extra_module_owner";
    public static final String EXTRA_MODULE_TITLE = "extra_module_title";
    public static final String EXTRA_MODULE_DESCRIPTION = "extra_module_description";

    // Validation Limits
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_NAME_LENGTH = 2;
}
