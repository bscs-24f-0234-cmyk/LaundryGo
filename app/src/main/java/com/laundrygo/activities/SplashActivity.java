package com.laundrygo.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.laundrygo.databinding.ActivitySplashBinding;
import com.laundrygo.repositories.AuthRepository;
import com.laundrygo.utils.NavigationHelper;

/**
 * Member 1: Branded Splash Screen.
 * Checks Firebase Authentication state and routes to Dashboard or Welcome screen.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1600L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final AuthRepository authRepository = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        handler.postDelayed(this::routeNext, SPLASH_DELAY_MS);
    }

    private void routeNext() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (authRepository.isUserLoggedIn()) {
            NavigationHelper.goToDashboard(this, true);
        } else {
            NavigationHelper.goToWelcome(this, true);
        }
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
