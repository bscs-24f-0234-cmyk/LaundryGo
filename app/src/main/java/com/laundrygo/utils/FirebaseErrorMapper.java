package com.laundrygo.utils;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.firestore.FirebaseFirestoreException;

/**
 * Translates Firebase Authentication, Firestore, and network exceptions
 * into clear, user-friendly messages.
 */
public final class FirebaseErrorMapper {

    private FirebaseErrorMapper() {
    }

    public static String mapError(Throwable throwable, String fallbackMessage) {
        if (throwable == null) {
            return fallbackMessage;
        }
        if (throwable instanceof FirebaseNetworkException) {
            return "Network error. Please check your internet connection and try again.";
        }
        if (throwable instanceof FirebaseAuthWeakPasswordException) {
            return "Password is too weak. Use at least 6 characters with letters and numbers.";
        }
        if (throwable instanceof FirebaseAuthUserCollisionException) {
            return "An account with this email already exists. Please log in instead.";
        }
        if (throwable instanceof FirebaseAuthInvalidUserException) {
            return "No account found with this email address.";
        }
        if (throwable instanceof FirebaseAuthInvalidCredentialsException) {
            return "Invalid email or password. Please check your credentials.";
        }
        if (throwable instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) throwable).getErrorCode();
            if ("ERROR_TOO_MANY_REQUESTS".equals(code)) {
                return "Too many attempts. Please wait a moment and try again.";
            }
            if ("ERROR_USER_DISABLED".equals(code)) {
                return "This account has been disabled. Please contact support.";
            }
        }
        if (throwable instanceof FirebaseFirestoreException) {
            FirebaseFirestoreException.Code code = ((FirebaseFirestoreException) throwable).getCode();
            if (code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                return "Permission denied. Please check your Firestore security rules.";
            }
            if (code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                return "Database service is temporarily unavailable. Please try again.";
            }
        }
        String msg = throwable.getMessage();
        return (msg != null && !msg.trim().isEmpty()) ? msg : fallbackMessage;
    }
}
