package com.adsight.ai.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.adsight.ai.data.model.Campaign;

import java.util.List;

@Dao
public interface CampaignDao {

    @Query("SELECT * FROM campaigns ORDER BY spend DESC")
    LiveData<List<Campaign>> getAllCampaigns();

    @Query("SELECT * FROM campaigns WHERE id = :id")
    LiveData<Campaign> getCampaignById(int id);

    @Insert
    void insertAll(Campaign... campaigns);

    @Query("SELECT COUNT(*) FROM campaigns")
    int getCount();
}
