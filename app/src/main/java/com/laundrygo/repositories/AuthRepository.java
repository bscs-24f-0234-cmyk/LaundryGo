package com.laundrygo.repositories;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.laundrygo.LaundryGoApp;
import com.laundrygo.utils.FirebaseErrorMapper;

/**
 * Repository handling Firebase Authentication operations for Member 1.
 */
public class AuthRepository {

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onError(String errorMessage);
    }

    public interface SimpleCallback {
        void onSuccess();
        void onError(String errorMessage);
    }

    private FirebaseAuth getAuth() {
        if (!LaundryGoApp.isFirebaseReady()) {
            return null;
        }
        return FirebaseAuth.getInstance();
    }

    public boolean isUserLoggedIn() {
        FirebaseAuth auth = getAuth();
        return auth != null && auth.getCurrentUser() != null;
    }

    public FirebaseUser getCurrentUser() {
        FirebaseAuth auth = getAuth();
        return auth != null ? auth.getCurrentUser() : null;
    }

    public void login(String email, String password, AuthCallback callback) {
        FirebaseAuth auth = getAuth();
        if (auth == null) {
            callback.onError("Firebase is not configured yet. Please add app/google-services.json.");
            return;
        }
        auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(e -> callback.onError(
                        FirebaseErrorMapper.mapError(e, "Login failed. Please try again.")
                ));
    }

    public void register(String email, String password, AuthCallback callback) {
        FirebaseAuth auth = getAuth();
        if (auth == null) {
            callback.onError("Firebase is not configured yet. Please add app/google-services.json.");
            return;
        }
        auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(e -> callback.onError(
                        FirebaseErrorMapper.mapError(e, "Registration failed. Please try again.")
                ));
    }

    public void sendPasswordResetEmail(String email, SimpleCallback callback) {
        FirebaseAuth auth = getAuth();
        if (auth == null) {
            callback.onError("Firebase is not configured yet. Please add app/google-services.json.");
            return;
        }
        auth.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(
                        FirebaseErrorMapper.mapError(e, "Could not send password reset email.")
                ));
    }

    public void logout() {
        FirebaseAuth auth = getAuth();
        if (auth != null) {
            auth.signOut();
        }
    }
}
