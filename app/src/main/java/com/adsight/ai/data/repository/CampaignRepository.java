package com.adsight.ai.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.adsight.ai.data.local.AppDatabase;
import com.adsight.ai.data.local.CampaignDao;
import com.adsight.ai.data.model.Campaign;

import java.util.List;

public class CampaignRepository {

    private final CampaignDao dao;

    public CampaignRepository(Application application) {
        dao = AppDatabase.getInstance(application).campaignDao();
    }

    public LiveData<List<Campaign>> getAllCampaigns() {
        return dao.getAllCampaigns();
    }

    public LiveData<Campaign> getCampaignById(int id) {
        return dao.getCampaignById(id);
    }
}
