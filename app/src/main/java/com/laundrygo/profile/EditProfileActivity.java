package com.laundrygo.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseUser;
import com.laundrygo.R;
import com.laundrygo.databinding.ActivityEditProfileBinding;
import com.laundrygo.models.User;
import com.laundrygo.repositories.AuthRepository;
import com.laundrygo.repositories.UserRepository;
import com.laundrygo.utils.Constants;
import com.laundrygo.utils.NavigationHelper;
import com.laundrygo.utils.ValidationUtils;

/**
 * Member 1: Customer Profile Editing Screen.
 * Allows updating Full Name, Phone Number, and Address in Firestore.
 */
public class EditProfileActivity extends AppCompatActivity {

    private ActivityEditProfileBinding binding;
    private final AuthRepository authRepository = new AuthRepository();
    private final UserRepository userRepository = new UserRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!authRepository.isUserLoggedIn()) {
            NavigationHelper.goToWelcome(this, true);
            finish();
            return;
        }

        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSaveProfile.setOnClickListener(v -> saveChanges());

        prefillUserFields();
    }

    private void prefillUserFields() {
        User passedUser = (User) getIntent().getSerializableExtra(Constants.EXTRA_USER_PROFILE);
        if (passedUser != null) {
            binding.etFullName.setText(passedUser.getFullName());
            binding.etPhone.setText(passedUser.getPhone());
            binding.etAddress.setText(passedUser.getAddress());
            return;
        }

        FirebaseUser firebaseUser = authRepository.getCurrentUser();
        if (firebaseUser == null) {
            return;
        }
        userRepository.getUserProfile(firebaseUser.getUid(), new UserRepository.UserCallback() {
            @Override
            public void onSuccess(User user) {
                binding.etFullName.setText(user.getFullName());
                binding.etPhone.setText(user.getPhone());
                binding.etAddress.setText(user.getAddress());
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(EditProfileActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveChanges() {
        clearErrors();

        String fullName = binding.etFullName.getText() != null ? binding.etFullName.getText().toString().trim() : "";
        String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";
        String address = binding.etAddress.getText() != null ? binding.etAddress.getText().toString().trim() : "";

        if (!ValidationUtils.isValidFullName(fullName)) {
            binding.tilFullName.setError("Enter your full name (at least 2 characters)");
            binding.etFullName.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            binding.tilPhone.setError("Enter a valid phone number (7–15 digits)");
            binding.etPhone.requestFocus();
            return;
        }
        if (!ValidationUtils.isNotEmpty(address)) {
            binding.tilAddress.setError("Please enter your pickup / delivery address");
            binding.etAddress.requestFocus();
            return;
        }

        FirebaseUser firebaseUser = authRepository.getCurrentUser();
        if (firebaseUser == null) {
            NavigationHelper.goToLogin(this, true);
            finish();
            return;
        }

        setLoading(true);
        userRepository.updateUserProfile(firebaseUser.getUid(), fullName, phone, address,
                new UserRepository.UpdateCallback() {
                    @Override
                    public void onSuccess() {
                        setLoading(false);
                        Toast.makeText(EditProfileActivity.this, R.string.profile_updated_success, Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        setLoading(false);
                        binding.tvEditProfileError.setText(errorMessage);
                        binding.tvEditProfileError.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void clearErrors() {
        binding.tilFullName.setError(null);
        binding.tilPhone.setError(null);
        binding.tilAddress.setError(null);
        binding.tvEditProfileError.setVisibility(View.GONE);
    }

    private void setLoading(boolean loading) {
        binding.btnSaveProfile.setEnabled(!loading);
        binding.btnSaveProfile.setText(loading ? "" : getString(R.string.save_changes));
        binding.pbSaveProfile.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
