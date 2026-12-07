package com.laundrygo.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import com.laundrygo.R;
import com.laundrygo.activities.WelcomeActivity;
import com.laundrygo.authentication.LoginActivity;
import com.laundrygo.authentication.RegisterActivity;
import com.laundrygo.dashboard.DashboardActivity;
import com.laundrygo.models.User;
import com.laundrygo.profile.EditProfileActivity;
import com.laundrygo.profile.ProfileActivity;

/**
 * Centralized navigation helper for Member 1 screens and Member 2/3 integration hooks.
 */
public final class NavigationHelper {

    private NavigationHelper() {
    }

    public static void goToWelcome(Context context, boolean clearStack) {
        Intent intent = new Intent(context, WelcomeActivity.class);
        if (clearStack) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        }
        context.startActivity(intent);
    }

    public static void goToLogin(Context context, boolean clearStack) {
        Intent intent = new Intent(context, LoginActivity.class);
        if (clearStack) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        }
        context.startActivity(intent);
    }

    public static void goToRegister(Context context) {
        context.startActivity(new Intent(context, RegisterActivity.class));
    }

    public static void goToDashboard(Context context, boolean clearStack) {
        Intent intent = new Intent(context, DashboardActivity.class);
        if (clearStack) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        }
        context.startActivity(intent);
    }

    public static void goToProfile(Context context) {
        Intent intent = new Intent(context, ProfileActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        context.startActivity(intent);
    }

    public static Intent createEditProfileIntent(Context context, User user) {
        Intent intent = new Intent(context, EditProfileActivity.class);
        if (user != null) {
            intent.putExtra(Constants.EXTRA_USER_PROFILE, user);
        }
        return intent;
    }

    public static void openModulePlaceholder(Context context, String owner, String title, String description) {
        Intent intent = new Intent(context, ModulePlaceholderActivity.class);
        intent.putExtra(Constants.EXTRA_MODULE_OWNER, owner);
        intent.putExtra(Constants.EXTRA_MODULE_TITLE, title);
        intent.putExtra(Constants.EXTRA_MODULE_DESCRIPTION, description);
        context.startActivity(intent);
    }

    public static boolean handleBottomNavSelection(Activity activity, int itemId) {
        if (itemId == R.id.nav_home) {
            if (!(activity instanceof DashboardActivity)) {
                goToDashboard(activity, false);
                activity.overridePendingTransition(0, 0);
            }
            return true;
        } else if (itemId == R.id.nav_services) {
            openModulePlaceholder(
                    activity,
                    "Member 2 Module",
                    "Laundry Services & Booking",
                    "Washing, Ironing, Dry Cleaning, Wash & Fold, cost estimation, and pickup scheduling will be integrated here by Member 2."
            );
            return false;
        } else if (itemId == R.id.nav_orders) {
            openModulePlaceholder(
                    activity,
                    "Member 3 Module",
                    "Order Tracking & History",
                    "Live order status tracking and past order history from Firestore will be integrated here by Member 3."
            );
            return false;
        } else if (itemId == R.id.nav_profile) {
            if (!(activity instanceof ProfileActivity)) {
                goToProfile(activity);
                activity.overridePendingTransition(0, 0);
            }
            return true;
        }
        return false;
    }
}
