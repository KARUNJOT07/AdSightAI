package com.adsight.ai.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity representing one ad campaign.
 * Computed metrics (ROAS, CTR, CPC, CPM) are derived on the fly.
 */
@Entity(tableName = "campaigns")
public class Campaign {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String platform;   // "Google Ads" or "Meta Ads"
    public double spend;      // actual spend (USD)
    public double budget;     // allocated budget (USD)
    public double revenue;    // attributed revenue (USD)
    public long   impressions;
    public long   clicks;
    public long   conversions;
    public String status;     // "ACTIVE" or "PAUSED"
    public String dateRange;  // display string e.g. "May 1–18, 2026"

    // ─── Computed helpers ────────────────────────────────────────────────────

    public double getRoas() {
        return (spend > 0) ? revenue / spend : 0.0;
    }

    public double getCtr() {
        return (impressions > 0) ? (double) clicks / impressions * 100.0 : 0.0;
    }

    public double getCpc() {
        return (clicks > 0) ? spend / clicks : 0.0;
    }

    public double getCpm() {
        return (impressions > 0) ? spend / impressions * 1000.0 : 0.0;
    }

    public double getBudgetUsedPercent() {
        return (budget > 0) ? spend / budget * 100.0 : 0.0;
    }

    /** Returns "Good", "Warning", or "Critical" based on ROAS thresholds. */
    public String getHealthStatus() {
        double roas = getRoas();
        if (roas >= 3.0) return "Good";
        if (roas >= 1.5) return "Warning";
        return "Critical";
    }
}
