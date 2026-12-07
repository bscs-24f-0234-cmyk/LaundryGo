package com.laundrygo.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.laundrygo.R;
import com.laundrygo.databinding.ItemRecentOrderBinding;
import com.laundrygo.models.Order;
import com.laundrygo.utils.Constants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter for recent customer orders on the Dashboard.
 */
public class RecentOrderAdapter extends RecyclerView.Adapter<RecentOrderAdapter.OrderViewHolder> {

    private final List<Order> orders = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public void setOrders(List<Order> newOrders) {
        orders.clear();
        if (newOrders != null) {
            orders.addAll(newOrders);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecentOrderBinding binding = ItemRecentOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(orders.get(position));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemRecentOrderBinding binding;

        OrderViewHolder(ItemRecentOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Order order) {
            Context context = binding.getRoot().getContext();
            String orderIdText = order.getOrderId() != null ? "#" + order.getOrderId() : "#Order";
            binding.tvOrderId.setText(orderIdText);
            binding.tvOrderServices.setText(
                    order.getServiceSummary() != null ? order.getServiceSummary() : "Laundry Service"
            );

            if (order.getCreatedAt() > 0) {
                binding.tvOrderDate.setText(dateFormat.format(new Date(order.getCreatedAt())));
            } else {
                binding.tvOrderDate.setText(order.getPickupDate() != null ? order.getPickupDate() : "");
            }

            String status = order.getStatus() != null ? order.getStatus() : Constants.STATUS_PENDING;
            binding.tvOrderStatus.setText(status);

            if (Constants.STATUS_DELIVERED.equalsIgnoreCase(status)) {
                binding.tvOrderStatus.setTextColor(ContextCompat.getColor(context, R.color.status_success));
                binding.tvOrderStatus.getBackground().setTint(ContextCompat.getColor(context, R.color.status_success_bg));
            } else if (Constants.STATUS_PENDING.equalsIgnoreCase(status)) {
                binding.tvOrderStatus.setTextColor(ContextCompat.getColor(context, R.color.status_warning));
                binding.tvOrderStatus.getBackground().setTint(ContextCompat.getColor(context, R.color.status_warning_bg));
            } else {
                binding.tvOrderStatus.setTextColor(ContextCompat.getColor(context, R.color.primary));
                binding.tvOrderStatus.getBackground().setTint(ContextCompat.getColor(context, R.color.primary_light));
            }
        }
    }
}
