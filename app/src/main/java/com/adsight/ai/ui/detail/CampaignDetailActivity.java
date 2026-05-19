package com.adsight.ai.ui.detail;

import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.adsight.ai.R;
import com.adsight.ai.data.model.Campaign;
import com.adsight.ai.databinding.ActivityCampaignDetailBinding;

public class CampaignDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CAMPAIGN_ID   = "campaign_id";
    public static final String EXTRA_CAMPAIGN_NAME = "campaign_name";

    private ActivityCampaignDetailBinding binding;
    private CampaignDetailViewModel viewModel;
    private Campaign currentCampaign;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCampaignDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        // Android 16 predictive-back compatible navigation
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());

        viewModel = new ViewModelProvider(this).get(CampaignDetailViewModel.class);

        int id     = getIntent().getIntExtra(EXTRA_CAMPAIGN_ID, -1);
        String name = getIntent().getStringExtra(EXTRA_CAMPAIGN_NAME);
        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle(name != null ? name : "Campaign Detail");

        viewModel.getCampaign(id).observe(this, campaign -> {
            if (campaign != null) {
                currentCampaign = campaign;
                populateUI(campaign);
            }
        });

        viewModel.getAiAnalysis().observe(this, text -> {
            if (text != null && !text.isEmpty()) {
                binding.tvAiAnalysis.setText(text);
                binding.cardAiAnalysis.setVisibility(View.VISIBLE);
            }
        });

        viewModel.isLoading().observe(this, loading -> {
            binding.progressAi.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnAnalyze.setEnabled(!loading);
            binding.btnAnalyze.setText(loading ? "Analyzing…" : "Generate AI Analysis");
        });

        binding.btnAnalyze.setOnClickListener(v -> {
            if (currentCampaign != null) viewModel.analyzeWithAI(currentCampaign);
        });
    }

    private void populateUI(Campaign c) {
        binding.tvPlatform.setText(c.platform);
        binding.tvDateRange.setText(c.dateRange);
        binding.tvStatus.setText(c.status);

        binding.tvRoasValue.setText(String.format("%.2fx", c.getRoas()));
        binding.tvCtrValue.setText(String.format("%.2f%%", c.getCtr()));
        binding.tvCpcValue.setText(String.format("$%.2f", c.getCpc()));
        binding.tvCpmValue.setText(String.format("$%.2f", c.getCpm()));
        binding.tvSpendValue.setText(String.format("$%,.0f", c.spend));
        binding.tvBudgetValue.setText(
                String.format("of $%,.0f budget (%.0f%% used)", c.budget, c.getBudgetUsedPercent()));
        binding.tvConversionsValue.setText(String.format("%,d", c.conversions));
        binding.tvRevenueValue.setText(String.format("$%,.0f", c.revenue));

        // Health indicator
        String health = c.getHealthStatus();
        binding.tvHealthStatus.setText("\u25cf " + health);
        int colorRes;
        switch (health) {
            case "Good":     colorRes = R.color.health_good;     break;
            case "Warning":  colorRes = R.color.health_warning;  break;
            default:         colorRes = R.color.health_critical; break;
        }
        binding.tvHealthStatus.setTextColor(ContextCompat.getColor(this, colorRes));

        // Budget progress bar
        binding.budgetProgress.setMax(100);
        binding.budgetProgress.setProgress((int) c.getBudgetUsedPercent());
    }
}
