package com.laundrygo.dashboard;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseUser;
import com.laundrygo.R;
import com.laundrygo.adapters.RecentOrderAdapter;
import com.laundrygo.databinding.ActivityDashboardBinding;
import com.laundrygo.models.Order;
import com.laundrygo.models.User;
import com.laundrygo.repositories.AuthRepository;
import com.laundrygo.repositories.OrderSummaryRepository;
import com.laundrygo.repositories.UserRepository;
import com.laundrygo.utils.NavigationHelper;
import com.laundrygo.utils.ValidationUtils;

import java.util.Calendar;
import java.util.List;

/**
 * Member 1: Customer Home Dashboard.
 * Displays personalized greeting, profile shortcut, current order summary,
 * active order count, recent orders (or clean empty state), and navigation.
 */
public class DashboardActivity extends AppCompatActivity {

    private ActivityDashboardBinding binding;
    private final AuthRepository authRepository = new AuthRepository();
    private final UserRepository userRepository = new UserRepository();
    private final OrderSummaryRepository orderSummaryRepository = new OrderSummaryRepository();
    private RecentOrderAdapter recentOrderAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!authRepository.isUserLoggedIn()) {
            NavigationHelper.goToWelcome(this, true);
            finish();
            return;
        }

        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRecyclerView();
        setupListeners();
        setupBottomNavigation();
        updateTimeGreeting();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!authRepository.isUserLoggedIn()) {
            NavigationHelper.goToWelcome(this, true);
            finish();
            return;
        }
        binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        loadDashboardData();
    }

    private void setupRecyclerView() {
        recentOrderAdapter = new RecentOrderAdapter();
        binding.rvRecentOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRecentOrders.setAdapter(recentOrderAdapter);
    }

    private void setupListeners() {
        binding.tvHeaderAvatar.setOnClickListener(v -> NavigationHelper.goToProfile(this));
        binding.cardProfile.setOnClickListener(v -> NavigationHelper.goToProfile(this));

        binding.btnNotifications.setOnClickListener(v -> NavigationHelper.openModulePlaceholder(
                this,
                "Member 4 Module",
                "Order Notifications",
                "Real-time order status notifications will be integrated here by Member 4."
        ));

        View.OnClickListener openServices = v -> NavigationHelper.openModulePlaceholder(
                this,
                "Member 2 Module",
                "Laundry Services & Booking",
                "Washing, Ironing, Dry Cleaning, Wash & Fold, cost estimation, and pickup scheduling will be integrated here by Member 2."
        );
        binding.btnHeroBookNow.setOnClickListener(openServices);
        binding.cardBookLaundry.setOnClickListener(openServices);

        binding.cardTrackOrder.setOnClickListener(v -> NavigationHelper.openModulePlaceholder(
                this,
                "Member 3 Module",
                "Track Your Order",
                "Live order status tracking from Firestore will be integrated here by Member 3."
        ));

        binding.cardOrderHistory.setOnClickListener(v -> NavigationHelper.openModulePlaceholder(
                this,
                "Member 3 Module",
                "Order History",
                "Completed and past laundry orders will be integrated here by Member 3."
        ));

        binding.swipeRefresh.setOnRefreshListener(this::loadDashboardData);
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        binding.bottomNavigation.setOnItemSelectedListener(item ->
                NavigationHelper.handleBottomNavSelection(this, item.getItemId())
        );
    }

    private void updateTimeGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) {
            binding.tvGreetingSub.setText("Good Morning!");
        } else if (hour < 17) {
            binding.tvGreetingSub.setText("Good Afternoon!");
        } else {
            binding.tvGreetingSub.setText("Good Evening!");
        }
    }

    private void loadDashboardData() {
        FirebaseUser currentUser = authRepository.getCurrentUser();
        if (currentUser == null) {
            binding.swipeRefresh.setRefreshing(false);
            return;
        }

        userRepository.getUserProfile(currentUser.getUid(), new UserRepository.UserCallback() {
            @Override
            public void onSuccess(User user) {
                String name = ValidationUtils.isNotEmpty(user.getFullName()) ? user.getFullName() : "Customer";
                String firstName = name.split("\\s+")[0];
                binding.tvGreetingName.setText(getString(R.string.hello_user_format, firstName));
                binding.tvHeaderAvatar.setText(ValidationUtils.extractInitials(name));
            }

            @Override
            public void onError(String errorMessage) {
                binding.tvGreetingName.setText(getString(R.string.hello_user_format, "Customer"));
            }
        });

        orderSummaryRepository.fetchCustomerOrderSummary(currentUser.getUid(),
                new OrderSummaryRepository.OrderSummaryCallback() {
                    @Override
                    public void onSuccess(List<Order> recentOrders, int activeOrderCount) {
                        binding.swipeRefresh.setRefreshing(false);
                        binding.tvActiveOrderCount.setText(String.valueOf(activeOrderCount));

                        if (activeOrderCount == 0) {
                            binding.tvOrderSummarySubtitle.setText("No active orders right now");
                        } else if (activeOrderCount == 1) {
                            binding.tvOrderSummarySubtitle.setText("You have 1 order in progress");
                        } else {
                            binding.tvOrderSummarySubtitle.setText("You have " + activeOrderCount + " orders in progress");
                        }

                        if (recentOrders == null || recentOrders.isEmpty()) {
                            binding.rvRecentOrders.setVisibility(View.GONE);
                            binding.cardEmptyOrders.setVisibility(View.VISIBLE);
                        } else {
                            binding.cardEmptyOrders.setVisibility(View.GONE);
                            binding.rvRecentOrders.setVisibility(View.VISIBLE);
                            recentOrderAdapter.setOrders(recentOrders);
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        binding.swipeRefresh.setRefreshing(false);
                        binding.rvRecentOrders.setVisibility(View.GONE);
                        binding.cardEmptyOrders.setVisibility(View.VISIBLE);
                        Toast.makeText(DashboardActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
