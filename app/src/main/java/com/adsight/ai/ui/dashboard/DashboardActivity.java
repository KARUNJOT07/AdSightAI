package com.adsight.ai.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.adsight.ai.databinding.ActivityDashboardBinding;
import com.adsight.ai.ui.detail.CampaignDetailActivity;
import com.adsight.ai.ui.qa.QAActivity;
import com.adsight.ai.ui.report.AIReportActivity;

public class DashboardActivity extends AppCompatActivity {

    private ActivityDashboardBinding binding;
    private DashboardViewModel viewModel;
    private CampaignAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        adapter = new CampaignAdapter(campaign -> {
            Intent intent = new Intent(this, CampaignDetailActivity.class);
            intent.putExtra(CampaignDetailActivity.EXTRA_CAMPAIGN_ID,   campaign.id);
            intent.putExtra(CampaignDetailActivity.EXTRA_CAMPAIGN_NAME, campaign.name);
            startActivity(intent);
        });

        binding.rvCampaigns.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCampaigns.setAdapter(adapter);

        viewModel.getCampaigns().observe(this, campaigns -> {
            adapter.submitList(campaigns);
            boolean empty = (campaigns == null || campaigns.isEmpty());
            binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        // FAB → Q&A chat
        binding.fabQa.setOnClickListener(v ->
                startActivity(new Intent(this, QAActivity.class)));

        // Portfolio Report button
        binding.btnReport.setOnClickListener(v ->
                startActivity(new Intent(this, AIReportActivity.class)));
    }
}
