package com.laundrygo.utils;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.laundrygo.databinding.ActivityModulePlaceholderBinding;

/**
 * Honest integration placeholder for Member 2, 3, and 4 modules.
 */
public class ModulePlaceholderActivity extends AppCompatActivity {

    private ActivityModulePlaceholderBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityModulePlaceholderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String owner = getIntent().getStringExtra(Constants.EXTRA_MODULE_OWNER);
        String title = getIntent().getStringExtra(Constants.EXTRA_MODULE_TITLE);
        String description = getIntent().getStringExtra(Constants.EXTRA_MODULE_DESCRIPTION);

        binding.tvToolbarTitle.setText(title != null ? title : "Module Integration");
        binding.tvModuleOwner.setText(owner != null ? owner : "Team Module");
        binding.tvModuleTitle.setText(title != null ? title : "Coming Soon");
        binding.tvModuleDescription.setText(description != null ? description : "");

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnBackToDashboard.setOnClickListener(v -> finish());
    }
}
