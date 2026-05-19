package com.adsight.ai.ui.qa;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.adsight.ai.data.model.Campaign;
import com.adsight.ai.data.model.QAMessage;
import com.adsight.ai.data.repository.CampaignRepository;
import com.adsight.ai.data.repository.GeminiRepository;

import java.util.ArrayList;
import java.util.List;

public class QAViewModel extends AndroidViewModel {

    private final CampaignRepository campaignRepo;
    private final GeminiRepository   geminiRepo;

    private final MutableLiveData<List<QAMessage>> messages  = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean>         isTyping  = new MutableLiveData<>(false);

    private List<Campaign> cachedCampaigns = new ArrayList<>();

    public QAViewModel(@NonNull Application application) {
        super(application);
        campaignRepo = new CampaignRepository(application);
        geminiRepo   = new GeminiRepository();

        // Pre-load campaign context for prompt building
        campaignRepo.getAllCampaigns().observeForever(list -> {
            if (list != null) cachedCampaigns = list;
        });

        // Welcome message
        List<QAMessage> initial = new ArrayList<>();
        initial.add(new QAMessage(
            "Hi! I'm AdSight AI \uD83D\uDCC8\n\nAsk me anything about your campaigns — " +
            "performance, trends, budget burn, or what to do next.", false));
        messages.setValue(initial);
    }

    public LiveData<List<QAMessage>> getMessages() { return messages; }
    public LiveData<Boolean>         isTyping()    { return isTyping; }

    public void sendMessage(String userText) {
        if (userText == null || userText.trim().isEmpty()) return;

        // Append user message
        List<QAMessage> current = safeList();
        current.add(new QAMessage(userText.trim(), true));
        messages.postValue(current);
        isTyping.postValue(true);

        geminiRepo.generate(buildPrompt(userText.trim()), new GeminiRepository.GeminiCallback() {
            @Override
            public void onResult(String text) {
                List<QAMessage> msgs = safeList();
                msgs.add(new QAMessage(text, false));
                messages.postValue(msgs);
                isTyping.postValue(false);
            }
            @Override
            public void onError(String error) {
                List<QAMessage> msgs = safeList();
                msgs.add(new QAMessage(
                    "\u26a0 " + error + "\n\nSet your API key in GeminiRepository.java", false));
                messages.postValue(msgs);
                isTyping.postValue(false);
            }
        });
    }

    private List<QAMessage> safeList() {
        List<QAMessage> current = messages.getValue();
        return current != null ? new ArrayList<>(current) : new ArrayList<>();
    }

    private String buildPrompt(String question) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are AdSight AI, a concise marketing analytics assistant.\n\n");
        sb.append("Current campaign data (May 2026):\n");
        for (Campaign c : cachedCampaigns) {
            sb.append(String.format(
                "• %s (%s, %s): ROAS %.2fx | CTR %.2f%% | " +
                "Spend $%.0f/$%.0f | Conv %d | Health: %s\n",
                c.name, c.platform, c.status,
                c.getRoas(), c.getCtr(), c.spend, c.budget,
                c.conversions, c.getHealthStatus()));
        }
        sb.append("\nUser: ").append(question);
        sb.append("\n\nBe concise (2–4 sentences). Use bullet points only when listing multiple items. " +
                  "Reference specific campaign names and numbers.");
        return sb.toString();
    }
}
