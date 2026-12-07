package com.laundrygo.repositories;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.laundrygo.LaundryGoApp;
import com.laundrygo.models.Order;
import com.laundrygo.utils.Constants;
import com.laundrygo.utils.FirebaseErrorMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Read-only repository used by Member 1's Dashboard to display real
 * customer order summaries from Firestore when available.
 * Returns an empty list when no orders exist (never fabricates fake data).
 */
public class OrderSummaryRepository {

    public interface OrderSummaryCallback {
        void onSuccess(List<Order> recentOrders, int activeOrderCount);
        void onError(String errorMessage);
    }

    public void fetchCustomerOrderSummary(String customerId, OrderSummaryCallback callback) {
        if (!LaundryGoApp.isFirebaseReady()) {
            callback.onSuccess(new ArrayList<>(), 0);
            return;
        }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection(Constants.COLLECTION_ORDERS)
                .whereEqualTo("customerId", customerId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(5)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Order> orders = new ArrayList<>();
                    int activeCount = 0;
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Order order = doc.toObject(Order.class);
                        if (order != null) {
                            if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
                                order.setOrderId(doc.getId());
                            }
                            orders.add(order);
                            if (!Constants.STATUS_DELIVERED.equalsIgnoreCase(order.getStatus())) {
                                activeCount++;
                            }
                        }
                    }
                    callback.onSuccess(orders, activeCount);
                })
                .addOnFailureListener(e -> callback.onError(
                        FirebaseErrorMapper.mapError(e, "Could not load order summary.")
                ));
    }
}
