package com.smartfinance.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.smartfinance.BuildConfig;
import com.smartfinance.databinding.ActivityAboutBinding;

public class AboutActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityAboutBinding binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbarAbout.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarAbout.setNavigationOnClickListener(v -> finish());
        binding.tvAppVersion.setText("Version " + BuildConfig.VERSION_NAME);
    }
}
