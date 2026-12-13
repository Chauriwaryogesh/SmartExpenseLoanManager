package com.smartfinance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.smartfinance.R;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityProfileSetupBinding;
import com.smartfinance.models.UserProfile;
import com.smartfinance.utils.Resource;
import com.smartfinance.viewmodels.ProfileViewModel;

public class ProfileSetupActivity extends AppCompatActivity {

    private static final String[] CURRENCIES = {"INR", "USD", "EUR", "GBP", "AED", "SGD"};
    private static final String[] TIMEZONES = {
            "Asia/Kolkata", "UTC", "Asia/Dubai", "Asia/Singapore", "Europe/London", "America/New_York"
    };

    private ActivityProfileSetupBinding binding;
    private ProfileViewModel profileViewModel;
    private UserProfile currentProfile;
    private boolean isInitialSetup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileSetupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        isInitialSetup = getIntent().getBooleanExtra(AppConstants.EXTRA_IS_INITIAL_SETUP, false);
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        setupToolbar();
        setupDropdowns();
        observeViewModel();
        setupClicks();
    }

    private void setupToolbar() {
        binding.toolbarProfile.setTitle(isInitialSetup ? R.string.profile_setup_title : R.string.profile_edit_title);
        if (!isInitialSetup) {
            binding.toolbarProfile.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
            binding.toolbarProfile.setNavigationOnClickListener(v -> finish());
        }
    }

    private void setupDropdowns() {
        binding.actvCurrency.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, CURRENCIES));
        binding.actvTimezone.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, TIMEZONES));
        binding.actvCurrency.setText(AppConstants.DEFAULT_CURRENCY, false);
        binding.actvTimezone.setText(AppConstants.DEFAULT_TIMEZONE, false);
    }

    private void observeViewModel() {
        profileViewModel.observeProfile().observe(this, profile -> {
            if (profile == null) return;
            currentProfile = profile;
            binding.etFullName.setText(profile.getFullName());
            binding.etEmail.setText(profile.getEmail());
            binding.etMobile.setText(profile.getMobileNumber());
            binding.actvCurrency.setText(
                    profile.getCurrency() != null ? profile.getCurrency() : AppConstants.DEFAULT_CURRENCY, false);
            binding.actvTimezone.setText(
                    profile.getTimezone() != null ? profile.getTimezone() : AppConstants.DEFAULT_TIMEZONE, false);
            if (profile.getProfileImageUrl() != null && !profile.getProfileImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(profile.getProfileImageUrl())
                        .placeholder(R.drawable.ic_person)
                        .into(binding.ivProfileAvatar);
            }
        });

        profileViewModel.getSaveProfileState().observe(this, resource -> {
            if (resource == null) return;
            setLoading(resource.getStatus() == Resource.Status.LOADING);
            if (resource.getStatus() == Resource.Status.SUCCESS) {
                if (isInitialSetup) {
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Snackbar.make(binding.getRoot(), "Profile saved.", Snackbar.LENGTH_SHORT).show();
                }
            } else if (resource.getStatus() == Resource.Status.ERROR) {
                Snackbar.make(binding.getRoot(),
                        resource.getMessage() != null ? resource.getMessage() : "Unable to save profile.",
                        Snackbar.LENGTH_LONG).show();
            }
        });

        profileViewModel.getLogoutState().observe(this, resource -> {
            if (resource == null) return;
            setLoading(resource.getStatus() == Resource.Status.LOADING);
            if (resource.getStatus() == Resource.Status.SUCCESS && Boolean.TRUE.equals(resource.getData())) {
                navigateToLogin();
            }
        });

        profileViewModel.getDeleteAccountState().observe(this, resource -> {
            if (resource == null) return;
            setLoading(resource.getStatus() == Resource.Status.LOADING);
            if (resource.getStatus() == Resource.Status.SUCCESS && Boolean.TRUE.equals(resource.getData())) {
                navigateToLogin();
            } else if (resource.getStatus() == Resource.Status.ERROR) {
                Snackbar.make(binding.getRoot(),
                        resource.getMessage() != null ? resource.getMessage() : "Account deletion failed.",
                        Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setupClicks() {
        binding.btnSaveProfile.setOnClickListener(v -> {
            String fullName = binding.etFullName.getText() != null ? binding.etFullName.getText().toString().trim() : "";
            if (fullName.isEmpty()) {
                binding.tilFullName.setError("Full name is required");
                return;
            }
            binding.tilFullName.setError(null);
            if (currentProfile == null) {
                Snackbar.make(binding.getRoot(), "User session not loaded yet.", Snackbar.LENGTH_SHORT).show();
                return;
            }
            currentProfile.setFullName(fullName);
            currentProfile.setMobileNumber(binding.etMobile.getText() != null ? binding.etMobile.getText().toString().trim() : "");
            currentProfile.setCurrency(binding.actvCurrency.getText().toString().trim());
            currentProfile.setTimezone(binding.actvTimezone.getText().toString().trim());
            profileViewModel.saveProfile(currentProfile);
        });

        binding.btnLogoutProfile.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.btn_logout, (d, w) -> profileViewModel.signOut())
                .show());

        binding.btnDeleteAccount.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_account_title)
                .setMessage(R.string.delete_account_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> profileViewModel.deleteAccount(this))
                .show());
    }

    private void setLoading(boolean loading) {
        binding.progressProfile.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSaveProfile.setEnabled(!loading);
        binding.btnLogoutProfile.setEnabled(!loading);
        binding.btnDeleteAccount.setEnabled(!loading);
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
