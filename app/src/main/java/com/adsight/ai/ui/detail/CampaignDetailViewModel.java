package com.adsight.ai.ui.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.adsight.ai.data.model.Campaign;
import com.adsight.ai.data.repository.CampaignRepository;
import com.adsight.ai.data.repository.GeminiRepository;

public class CampaignDetailViewModel extends AndroidViewModel {

    private final CampaignRepository campaignRepo;
    private final GeminiRepository   geminiRepo;

    private final MutableLiveData<String>  aiAnalysis = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading  = new MutableLiveData<>(false);

    public CampaignDetailViewModel(@NonNull Application application) {
        super(application);
        campaignRepo = new CampaignRepository(application);
        geminiRepo   = new GeminiRepository();
    }

    public LiveData<Campaign> getCampaign(int id) { return campaignRepo.getCampaignById(id); }
    public LiveData<String>   getAiAnalysis()     { return aiAnalysis; }
    public LiveData<Boolean>  isLoading()         { return isLoading; }

    /** Sends campaign metrics to Gemini and posts the analysis to LiveData. */
    public void analyzeWithAI(Campaign c) {
        isLoading.postValue(true);
        geminiRepo.generate(buildPrompt(c), new GeminiRepository.GeminiCallback() {
            @Override
            public void onResult(String text) {
                aiAnalysis.postValue(text);
                isLoading.postValue(false);
            }
            @Override
            public void onError(String error) {
                aiAnalysis.postValue("\u26a0 " + error +
                        "\n\nEnsure GEMINI_API_KEY is set in GeminiRepository.java");
                isLoading.postValue(false);
            }
        });
    }

    private String buildPrompt(Campaign c) {
        return String.format(
            "You are an expert digital marketing analyst. Write a concise 3-paragraph analysis:\n\n" +
            "Campaign: %s\nPlatform: %s\nStatus: %s\n" +
            "Spend: $%.2f of $%.2f budget (%.0f%% used)\n" +
            "Revenue: $%.2f | ROAS: %.2fx\n" +
            "Impressions: %,d | Clicks: %,d | CTR: %.2f%%\n" +
            "CPC: $%.2f | CPM: $%.2f | Conversions: %,d\n\n" +
            "Para 1 – Performance summary (2-3 sentences)\n" +
            "Para 2 – Key insight or risk\n" +
            "Para 3 – One specific recommended action\n\n" +
            "Be direct and specific. No generic advice.",
            c.name, c.platform, c.status,
            c.spend, c.budget, c.getBudgetUsedPercent(),
            c.revenue, c.getRoas(),
            c.impressions, c.clicks, c.getCtr(),
            c.getCpc(), c.getCpm(), c.conversions
        );
    }
}
