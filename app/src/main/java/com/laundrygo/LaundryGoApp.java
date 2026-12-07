package com.laundrygo;

import android.app.Application;

import com.google.firebase.FirebaseApp;

/**
 * Application entry point for LaundryGo.
 * Safely checks Firebase initialization so the app does not crash if
 * google-services.json has not been added yet during local UI review.
 */
public class LaundryGoApp extends Application {

    private static boolean firebaseReady = false;

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
            }
            firebaseReady = !FirebaseApp.getApps(this).isEmpty();
        } catch (Exception e) {
            firebaseReady = false;
        }
    }

    public static boolean isFirebaseReady() {
        return firebaseReady;
    }
}
