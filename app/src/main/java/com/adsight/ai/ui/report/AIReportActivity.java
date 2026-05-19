package com.adsight.ai.ui.report;

import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.adsight.ai.databinding.ActivityAiReportBinding;

public class AIReportActivity extends AppCompatActivity {

    private ActivityAiReportBinding binding;
    private AIReportViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAiReportBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        // Android 16 predictive-back compatible
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());

        viewModel = new ViewModelProvider(this).get(AIReportViewModel.class);

        viewModel.getReport().observe(this, text -> {
            if (text != null) {
                binding.tvReport.setText(text);
                binding.scrollReport.setVisibility(View.VISIBLE);
            }
        });

        viewModel.isLoading().observe(this, loading -> {
            binding.progressReport.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnGenerate.setEnabled(!loading);
            binding.btnGenerate.setText(loading ? "Generating…" : "Generate Portfolio Report");
        });

        binding.btnGenerate.setOnClickListener(v -> viewModel.generateReport());
    }
}
