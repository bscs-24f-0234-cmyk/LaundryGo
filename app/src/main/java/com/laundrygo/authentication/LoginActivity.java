package com.laundrygo.authentication;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseUser;
import com.laundrygo.R;
import com.laundrygo.databinding.ActivityLoginBinding;
import com.laundrygo.repositories.AuthRepository;
import com.laundrygo.utils.NavigationHelper;
import com.laundrygo.utils.ValidationUtils;

/**
 * Member 1: Customer Login Screen with Firebase Authentication,
 * validation, loading state, password reset, and user-friendly error handling.
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private final AuthRepository authRepository = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
        binding.tvGoToRegister.setOnClickListener(v -> NavigationHelper.goToRegister(this));
    }

    private void attemptLogin() {
        clearErrors();

        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";

        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError("Please enter a valid email address");
            binding.etEmail.requestFocus();
            return;
        }
        if (!ValidationUtils.isNotEmpty(password)) {
            binding.tilPassword.setError("Please enter your password");
            binding.etPassword.requestFocus();
            return;
        }

        setLoading(true);
        authRepository.login(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                setLoading(false);
                NavigationHelper.goToDashboard(LoginActivity.this, true);
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                showErrorBanner(errorMessage);
            }
        });
    }

    private void showForgotPasswordDialog() {
        final EditText emailInput = new EditText(this);
        emailInput.setHint(getString(R.string.email_hint));
        emailInput.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        int pad = getResources().getDimensionPixelSize(R.dimen.spacing_md);
        emailInput.setPadding(pad, pad, pad, pad);

        if (binding.etEmail.getText() != null && !binding.etEmail.getText().toString().trim().isEmpty()) {
            emailInput.setText(binding.etEmail.getText().toString().trim());
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.reset_password_title)
                .setMessage(R.string.reset_password_message)
                .setView(emailInput)
                .setPositiveButton(R.string.send_reset_link, (dialog, which) -> {
                    String resetEmail = emailInput.getText().toString().trim();
                    if (!ValidationUtils.isValidEmail(resetEmail)) {
                        Toast.makeText(this, "Please enter a valid email address.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    setLoading(true);
                    authRepository.sendPasswordResetEmail(resetEmail, new AuthRepository.SimpleCallback() {
                        @Override
                        public void onSuccess() {
                            setLoading(false);
                            Toast.makeText(LoginActivity.this, R.string.password_reset_sent, Toast.LENGTH_LONG).show();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            setLoading(false);
                            showErrorBanner(errorMessage);
                        }
                    });
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void clearErrors() {
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tvLoginError.setVisibility(View.GONE);
    }

    private void showErrorBanner(String message) {
        binding.tvLoginError.setText(message);
        binding.tvLoginError.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        binding.btnLogin.setEnabled(!loading);
        binding.btnLogin.setText(loading ? "" : getString(R.string.login));
        binding.pbLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
