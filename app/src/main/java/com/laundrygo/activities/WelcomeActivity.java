package com.laundrygo.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.laundrygo.databinding.ActivityWelcomeBinding;
import com.laundrygo.utils.NavigationHelper;

/**
 * Member 1: Welcome / Onboarding Screen.
 * Introduces LaundryGo and provides navigation to Registration and Login.
 */
public class WelcomeActivity extends AppCompatActivity {

    private ActivityWelcomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnGetStarted.setOnClickListener(v -> NavigationHelper.goToRegister(this));
        binding.btnWelcomeLogin.setOnClickListener(v -> NavigationHelper.goToLogin(this, false));
        binding.tvWelcomeRegister.setOnClickListener(v -> NavigationHelper.goToRegister(this));
    }
}
