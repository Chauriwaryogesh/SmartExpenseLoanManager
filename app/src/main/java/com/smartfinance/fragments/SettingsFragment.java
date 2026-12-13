package com.smartfinance.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.smartfinance.R;
import com.smartfinance.activities.AboutActivity;
import com.smartfinance.activities.LoginActivity;
import com.smartfinance.activities.PaymentHistoryActivity;
import com.smartfinance.activities.ProfileSetupActivity;
import com.smartfinance.activities.ReminderSettingsActivity;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.FragmentSettingsBinding;
import com.smartfinance.utils.Resource;
import com.smartfinance.utils.ThemePreferences;
import com.smartfinance.viewmodels.ProfileViewModel;

public class SettingsFragment extends Fragment {
    private FragmentSettingsBinding binding;
    private ProfileViewModel profileViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);

        binding.switchDarkMode.setChecked(ThemePreferences.isDarkModeEnabled(requireContext()));
        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) ->
                ThemePreferences.setDarkModeEnabled(requireContext(), isChecked));

        binding.cardUserProfile.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ProfileSetupActivity.class);
            intent.putExtra(AppConstants.EXTRA_IS_INITIAL_SETUP, false);
            startActivity(intent);
        });

        binding.btnOpenReminderSettings.setOnClickListener(v -> startActivity(new Intent(requireContext(), ReminderSettingsActivity.class)));
        binding.btnOpenPaymentHistory.setOnClickListener(v -> startActivity(new Intent(requireContext(), PaymentHistoryActivity.class)));

        binding.btnOpenAbout.setOnClickListener(v -> startActivity(new Intent(requireContext(), AboutActivity.class)));
        binding.btnSettingsLogout.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.btn_logout, (d, w) -> profileViewModel.signOut())
                .show());

        profileViewModel.observeProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile == null) return;
            binding.tvSettingsName.setText(profile.getFullName() != null && !profile.getFullName().isEmpty()
                    ? profile.getFullName() : getString(R.string.profile_edit_title));
            binding.tvSettingsEmail.setText(profile.getEmail());
            if (profile.getProfileImageUrl() != null && !profile.getProfileImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(profile.getProfileImageUrl())
                        .placeholder(R.drawable.ic_person)
                        .into(binding.ivSettingsAvatar);
            }
        });

        profileViewModel.getLogoutState().observe(getViewLifecycleOwner(), resource -> {
            if (resource != null && resource.getStatus() == Resource.Status.SUCCESS && Boolean.TRUE.equals(resource.getData())) {
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
