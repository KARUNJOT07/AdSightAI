package com.adsight.ai.data.local;

import com.adsight.ai.data.model.Campaign;

/**
 * Provides realistic mock ad campaign data for the prototype.
 * In production, this data would come from Meta Marketing API v20
 * and Google Ads API v17.
 */
public class DatabaseSeeder {

    public static Campaign[] getSeedData() {
        Campaign[] campaigns = new Campaign[5];

        // ── Google Ads ──────────────────────────────────────────────────────

        Campaign c1 = new Campaign();
        c1.name        = "Summer Sale – Search";
        c1.platform    = "Google Ads";
        c1.spend       = 4250.00;
        c1.budget      = 6000.00;
        c1.revenue     = 18700.00;
        c1.impressions = 142000;
        c1.clicks      = 4826;
        c1.conversions = 187;
        c1.status      = "ACTIVE";
        c1.dateRange   = "May 1–18, 2026";
        campaigns[0]   = c1;

        Campaign c2 = new Campaign();
        c2.name        = "Brand Awareness – Display";
        c2.platform    = "Google Ads";
        c2.spend       = 1800.00;
        c2.budget      = 2500.00;
        c2.revenue     = 4200.00;
        c2.impressions = 390000;
        c2.clicks      = 1170;
        c2.conversions = 42;
        c2.status      = "ACTIVE";
        c2.dateRange   = "May 1–18, 2026";
        campaigns[1]   = c2;

        Campaign c3 = new Campaign();
        c3.name        = "Retargeting – Shopping";
        c3.platform    = "Google Ads";
        c3.spend       = 980.00;
        c3.budget      = 1200.00;
        c3.revenue     = 1100.00;
        c3.impressions = 52000;
        c3.clicks      = 1040;
        c3.conversions = 22;
        c3.status      = "PAUSED";
        c3.dateRange   = "May 1–18, 2026";
        campaigns[2]   = c3;

        // ── Meta Ads ────────────────────────────────────────────────────────

        Campaign c4 = new Campaign();
        c4.name        = "New Collection – Feed Ads";
        c4.platform    = "Meta Ads";
        c4.spend       = 3100.00;
        c4.budget      = 4000.00;
        c4.revenue     = 12700.00;
        c4.impressions = 228000;
        c4.clicks      = 6384;
        c4.conversions = 127;
        c4.status      = "ACTIVE";
        c4.dateRange   = "May 1–18, 2026";
        campaigns[3]   = c4;

        Campaign c5 = new Campaign();
        c5.name        = "Lookalike Prospecting";
        c5.platform    = "Meta Ads";
        c5.spend       = 2200.00;
        c5.budget      = 3000.00;
        c5.revenue     = 5060.00;
        c5.impressions = 185000;
        c5.clicks      = 3330;
        c5.conversions = 55;
        c5.status      = "ACTIVE";
        c5.dateRange   = "May 1–18, 2026";
        campaigns[4]   = c5;

        return campaigns;
    }
}
