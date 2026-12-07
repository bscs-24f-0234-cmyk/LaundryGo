package com.laundrygo.repositories;

import com.google.firebase.firestore.FirebaseFirestore;
import com.laundrygo.LaundryGoApp;
import com.laundrygo.models.User;
import com.laundrygo.utils.Constants;
import com.laundrygo.utils.FirebaseErrorMapper;

import java.util.HashMap;
import java.util.Map;

/**
 * Repository handling Firestore user profile operations under collection: users/{uid}.
 */
public class UserRepository {

    public interface UserCallback {
        void onSuccess(User user);
        void onError(String errorMessage);
    }

    public interface UpdateCallback {
        void onSuccess();
        void onError(String errorMessage);
    }

    private FirebaseFirestore getDb() {
        if (!LaundryGoApp.isFirebaseReady()) {
            return null;
        }
        return FirebaseFirestore.getInstance();
    }

    public void createUserProfile(User user, UpdateCallback callback) {
        FirebaseFirestore db = getDb();
        if (db == null) {
            callback.onError("Firebase is not configured yet. Please add app/google-services.json.");
            return;
        }
        db.collection(Constants.COLLECTION_USERS)
                .document(user.getUid())
                .set(user)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(
                        FirebaseErrorMapper.mapError(e, "Failed to save user profile.")
                ));
    }

    public void getUserProfile(String uid, UserCallback callback) {
        FirebaseFirestore db = getDb();
        if (db == null) {
            callback.onError("Firebase is not configured yet.");
            return;
        }
        db.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        User user = snapshot.toObject(User.class);
                        if (user != null) {
                            callback.onSuccess(user);
                        } else {
                            callback.onError("Unable to read profile data.");
                        }
                    } else {
                        callback.onError("Profile not found.");
                    }
                })
                .addOnFailureListener(e -> callback.onError(
                        FirebaseErrorMapper.mapError(e, "Failed to load profile.")
                ));
    }

    public void updateUserProfile(String uid, String fullName, String phone, String address, UpdateCallback callback) {
        FirebaseFirestore db = getDb();
        if (db == null) {
            callback.onError("Firebase is not configured yet.");
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName.trim());
        updates.put("phone", phone.trim());
        updates.put("address", address != null ? address.trim() : "");
        updates.put("updatedAt", System.currentTimeMillis());

        db.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .update(updates)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(
                        FirebaseErrorMapper.mapError(e, "Failed to update profile.")
                ));
    }
}
