package com.laundrygo.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseUser;
import com.laundrygo.R;
import com.laundrygo.databinding.ActivityProfileBinding;
import com.laundrygo.models.User;
import com.laundrygo.repositories.AuthRepository;
import com.laundrygo.repositories.UserRepository;
import com.laundrygo.utils.NavigationHelper;
import com.laundrygo.utils.ValidationUtils;

/**
 * Member 1: Customer Profile Screen.
 * Loads customer details from Firestore, supports Edit Profile,
 * Password Reset, and Logout.
 */
public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private final AuthRepository authRepository = new AuthRepository();
    private final UserRepository userRepository = new UserRepository();
    private User currentUserProfile;

    private final ActivityResultLauncher<Intent> editProfileLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadUserProfile();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!authRepository.isUserLoggedIn()) {
            NavigationHelper.goToWelcome(this, true);
            finish();
            return;
        }

        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupListeners();
        setupBottomNavigation();
        loadUserProfile();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!authRepository.isUserLoggedIn()) {
            NavigationHelper.goToWelcome(this, true);
            finish();
            return;
        }
        binding.bottomNavigation.setSelectedItemId(R.id.nav_profile);
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnEditProfile.setOnClickListener(v -> {
            Intent intent = NavigationHelper.createEditProfileIntent(this, currentUserProfile);
            editProfileLauncher.launch(intent);
        });

        binding.btnChangePassword.setOnClickListener(v -> sendPasswordReset());
        binding.btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setSelectedItemId(R.id.nav_profile);
        binding.bottomNavigation.setOnItemSelectedListener(item ->
                NavigationHelper.handleBottomNavSelection(this, item.getItemId())
        );
    }

    private void loadUserProfile() {
        FirebaseUser firebaseUser = authRepository.getCurrentUser();
        if (firebaseUser == null) {
            return;
        }
        binding.pbProfile.setVisibility(View.VISIBLE);
        binding.tvProfileEmail.setText(firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "");

        userRepository.getUserProfile(firebaseUser.getUid(), new UserRepository.UserCallback() {
            @Override
            public void onSuccess(User user) {
                binding.pbProfile.setVisibility(View.GONE);
                currentUserProfile = user;

                String name = ValidationUtils.isNotEmpty(user.getFullName()) ? user.getFullName() : "Customer";
                binding.tvProfileName.setText(name);
                binding.tvProfileInitials.setText(ValidationUtils.extractInitials(name));
                binding.tvProfileEmail.setText(ValidationUtils.isNotEmpty(user.getEmail()) ? user.getEmail() : "-");
                binding.tvProfilePhone.setText(ValidationUtils.isNotEmpty(user.getPhone()) ? user.getPhone() : "-");
                binding.tvProfileAddress.setText(
                        ValidationUtils.isNotEmpty(user.getAddress())
                                ? user.getAddress()
                                : getString(R.string.address_not_set)
                );
            }

            @Override
            public void onError(String errorMessage) {
                binding.pbProfile.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendPasswordReset() {
        FirebaseUser firebaseUser = authRepository.getCurrentUser();
        if (firebaseUser == null || !ValidationUtils.isValidEmail(firebaseUser.getEmail())) {
            Toast.makeText(this, "No valid email associated with this account.", Toast.LENGTH_SHORT).show();
            return;
        }
        authRepository.sendPasswordResetEmail(firebaseUser.getEmail(), new AuthRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(ProfileActivity.this, R.string.password_reset_sent, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(ProfileActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setPositiveButton(R.string.logout, (dialog, which) -> {
                    authRepository.logout();
                    NavigationHelper.goToLogin(ProfileActivity.this, true);
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
