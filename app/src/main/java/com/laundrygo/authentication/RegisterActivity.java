package com.laundrygo.authentication;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseUser;
import com.laundrygo.R;
import com.laundrygo.databinding.ActivityRegisterBinding;
import com.laundrygo.models.User;
import com.laundrygo.repositories.AuthRepository;
import com.laundrygo.repositories.UserRepository;
import com.laundrygo.utils.Constants;
import com.laundrygo.utils.NavigationHelper;
import com.laundrygo.utils.ValidationUtils;

/**
 * Member 1: Customer Registration Screen.
 * Creates a Firebase Auth account and stores the customer profile in Firestore (users/{uid})
 * without ever storing plain-text passwords.
 */
public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private final AuthRepository authRepository = new AuthRepository();
    private final UserRepository userRepository = new UserRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegister.setOnClickListener(v -> attemptRegistration());
        binding.tvGoToLogin.setOnClickListener(v -> {
            NavigationHelper.goToLogin(this, false);
            finish();
        });
    }

    private void attemptRegistration() {
        clearErrors();

        String fullName = getText(binding.etFullName);
        String email = getText(binding.etEmail);
        String phone = getText(binding.etPhone);
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
        String confirmPassword = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString() : "";

        if (!ValidationUtils.isValidFullName(fullName)) {
            binding.tilFullName.setError("Enter your full name (at least 2 characters)");
            binding.etFullName.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError("Enter a valid email address");
            binding.etEmail.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            binding.tilPhone.setError("Enter a valid phone number (7–15 digits)");
            binding.etPhone.requestFocus();
            return;
        }
        if (!ValidationUtils.isStrongPassword(password)) {
            binding.tilPassword.setError("Password must be at least 6 characters and include a letter and a number");
            binding.etPassword.requestFocus();
            return;
        }
        if (!ValidationUtils.passwordsMatch(password, confirmPassword)) {
            binding.tilConfirmPassword.setError("Passwords do not match");
            binding.etConfirmPassword.requestFocus();
            return;
        }

        setLoading(true);
        authRepository.register(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser firebaseUser) {
                if (firebaseUser == null) {
                    setLoading(false);
                    showErrorBanner("Account created, but user session was unavailable. Please log in.");
                    return;
                }
                long now = System.currentTimeMillis();
                User newUser = new User(
                        firebaseUser.getUid(),
                        fullName,
                        email,
                        phone,
                        "",
                        Constants.ROLE_CUSTOMER,
                        now,
                        now
                );
                userRepository.createUserProfile(newUser, new UserRepository.UpdateCallback() {
                    @Override
                    public void onSuccess() {
                        setLoading(false);
                        Toast.makeText(RegisterActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                        NavigationHelper.goToDashboard(RegisterActivity.this, true);
                        finish();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        setLoading(false);
                        showErrorBanner("Account created, but profile save failed: " + errorMessage);
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                showErrorBanner(errorMessage);
            }
        });
    }

    private String getText(com.google.android.material.textfield.TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void clearErrors() {
        binding.tilFullName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPhone.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);
        binding.tvRegisterError.setVisibility(View.GONE);
    }

    private void showErrorBanner(String message) {
        binding.tvRegisterError.setText(message);
        binding.tvRegisterError.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        binding.btnRegister.setEnabled(!loading);
        binding.btnRegister.setText(loading ? "" : getString(R.string.register));
        binding.pbRegister.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
