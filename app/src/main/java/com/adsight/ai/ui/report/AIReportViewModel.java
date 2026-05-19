package com.adsight.ai.ui.report;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.adsight.ai.data.model.Campaign;
import com.adsight.ai.data.repository.CampaignRepository;
import com.adsight.ai.data.repository.GeminiRepository;

import java.util.List;

public class AIReportViewModel extends AndroidViewModel {

    private final CampaignRepository campaignRepo;
    private final GeminiRepository   geminiRepo;

    private final MutableLiveData<String>  report    = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    private List<Campaign> cachedCampaigns;

    public AIReportViewModel(@NonNull Application application) {
        super(application);
        campaignRepo = new CampaignRepository(application);
        geminiRepo   = new GeminiRepository();
        campaignRepo.getAllCampaigns().observeForever(list -> cachedCampaigns = list);
    }

    public LiveData<String>  getReport()   { return report; }
    public LiveData<Boolean> isLoading()   { return isLoading; }

    public void generateReport() {
        if (cachedCampaigns == null || cachedCampaigns.isEmpty()) {
            report.postValue("No campaign data available. Please wait for database to load.");
            return;
        }
        isLoading.postValue(true);
        geminiRepo.generate(buildPrompt(), new GeminiRepository.GeminiCallback() {
            @Override
            public void onResult(String text) {
                report.postValue(text);
                isLoading.postValue(false);
            }
            @Override
            public void onError(String error) {
                report.postValue("\u26a0 Error: " + error +
                        "\n\nEnsure GEMINI_API_KEY is set in GeminiRepository.java");
                isLoading.postValue(false);
            }
        });
    }

    private String buildPrompt() {
        StringBuilder sb = new StringBuilder();
        sb.append("You are a senior marketing analyst. Write a professional 4-section portfolio report.\n\n");
        sb.append("CAMPAIGN PORTFOLIO — May 2026\n\n");

        double totalSpend = 0, totalRevenue = 0, totalConversions = 0;
        for (Campaign c : cachedCampaigns) {
            sb.append(String.format("• %s (%s, %s)\n", c.name, c.platform, c.status));
            sb.append(String.format(
                "  Spend $%.0f | Revenue $%.0f | ROAS %.2fx | CTR %.2f%% | Conv %d | Health: %s\n",
                c.spend, c.revenue, c.getRoas(), c.getCtr(), c.conversions, c.getHealthStatus()));
            totalSpend       += c.spend;
            totalRevenue     += c.revenue;
            totalConversions += c.conversions;
        }

        sb.append(String.format(
            "\nPORTFOLIO TOTALS: Spend $%.0f | Revenue $%.0f | ROAS %.2fx | Conversions %.0f\n",
            totalSpend, totalRevenue,
            totalSpend > 0 ? totalRevenue / totalSpend : 0,
            totalConversions));

        sb.append("\nWrite these four sections:\n");
        sb.append("1. Executive Summary (3 sentences — overall health, top metric, portfolio ROAS)\n");
        sb.append("2. Top Performer — name it, explain why with specific numbers\n");
        sb.append("3. Underperformer / Risk — name it, explain the risk\n");
        sb.append("4. Three Prioritised Action Items — specific, numbered, actionable\n\n");
        sb.append("Use professional tone. Reference actual campaign names and metrics.");

        return sb.toString();
    }
}
