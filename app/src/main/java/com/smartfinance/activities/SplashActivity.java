package com.smartfinance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.smartfinance.databinding.ActivitySplashBinding;
import com.smartfinance.viewmodels.AuthViewModel;

public class SplashActivity extends AppCompatActivity {
    private static final long SPLASH_DELAY_MS = 600L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        AuthViewModel authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Class<?> destination = authViewModel.isSignedIn() ? MainActivity.class : LoginActivity.class;
            Intent intent = new Intent(SplashActivity.this, destination);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }, SPLASH_DELAY_MS);
    }
}
