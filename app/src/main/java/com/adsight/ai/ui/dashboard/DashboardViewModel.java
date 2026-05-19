package com.adsight.ai.ui.dashboard;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.adsight.ai.data.model.Campaign;
import com.adsight.ai.data.repository.CampaignRepository;

import java.util.List;

public class DashboardViewModel extends AndroidViewModel {

    private final CampaignRepository repository;
    private final LiveData<List<Campaign>> campaigns;

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        repository = new CampaignRepository(application);
        campaigns  = repository.getAllCampaigns();
    }

    public LiveData<List<Campaign>> getCampaigns() {
        return campaigns;
    }
}
