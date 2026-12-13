package com.smartfinance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityLoginBinding;
import com.smartfinance.models.UserProfile;
import com.smartfinance.utils.Resource;
import com.smartfinance.viewmodels.AuthViewModel;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        observeAuthState();

        binding.btnContinueGoogle.setOnClickListener(v -> authViewModel.signInWithGoogle(this));
    }

    private void observeAuthState() {
        authViewModel.getSignInState().observe(this, resource -> {
            if (resource == null) return;
            if (resource.getStatus() == Resource.Status.LOADING) {
                binding.progressLogin.setVisibility(View.VISIBLE);
                binding.btnContinueGoogle.setEnabled(false);
            } else if (resource.getStatus() == Resource.Status.SUCCESS) {
                binding.progressLogin.setVisibility(View.GONE);
                binding.btnContinueGoogle.setEnabled(true);
                UserProfile profile = resource.getData();
                boolean needsProfileSetup = profile == null
                        || profile.getFullName() == null
                        || profile.getFullName().trim().isEmpty();
                Intent intent;
                if (needsProfileSetup) {
                    intent = new Intent(this, ProfileSetupActivity.class);
                    intent.putExtra(AppConstants.EXTRA_IS_INITIAL_SETUP, true);
                } else {
                    intent = new Intent(this, MainActivity.class);
                }
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else if (resource.getStatus() == Resource.Status.ERROR) {
                binding.progressLogin.setVisibility(View.GONE);
                binding.btnContinueGoogle.setEnabled(true);
                String msg = resource.getMessage() != null ? resource.getMessage() : "Sign-in failed.";
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
            }
        });
    }
}
