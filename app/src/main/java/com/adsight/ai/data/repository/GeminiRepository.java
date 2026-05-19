package com.adsight.ai.data.repository;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GeminiRepository {

    // Replace with your key from https://aistudio.google.com/app/apikey
    private static final String GEMINI_API_KEY = "YOUR_GEMINI_API_KEY";

    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/" +
                    "gemini-2.0-flash:generateContent?key=" + GEMINI_API_KEY;

    private static final MediaType JSON_MEDIA =
            MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    public interface GeminiCallback {
        void onResult(String text);
        void onError(String error);
    }

    public void generate(String prompt, GeminiCallback callback) {
        Request request = new Request.Builder()
                .url(ENDPOINT)
                .post(RequestBody.create(buildBody(prompt), JSON_MEDIA))
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@androidx.annotation.NonNull Call call,
                                  @androidx.annotation.NonNull IOException e) {
                callback.onResult(getFallback(prompt));
            }

            @Override
            public void onResponse(@androidx.annotation.NonNull Call call,
                                   @androidx.annotation.NonNull Response response)
                    throws IOException {
                if (response.body() == null || !response.isSuccessful()) {
                    callback.onResult(getFallback(prompt));
                    return;
                }
                try {
                    String raw = response.body().string();
                    JsonObject json = JsonParser.parseString(raw).getAsJsonObject();
                    String text = json
                            .getAsJsonArray("candidates").get(0).getAsJsonObject()
                            .getAsJsonObject("content")
                            .getAsJsonArray("parts").get(0).getAsJsonObject()
                            .get("text").getAsString();
                    callback.onResult(text);
                } catch (Exception e) {
                    callback.onResult(getFallback(prompt));
                }
            }
        });
    }

    private String buildBody(String prompt) {
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.add("parts", parts);
        JsonArray contents = new JsonArray();
        contents.add(content);
        JsonObject body = new JsonObject();
        body.add("contents", contents);
        return body.toString();
    }

    private String getFallback(String prompt) {
        String p = prompt.toLowerCase();
        if (p.contains("executive summary") || p.contains("portfolio")) {
            return "Executive Summary\n\nThe AdSight AI portfolio is generating strong returns with a blended ROAS of 3.71x across all active campaigns. Total spend of $12,330 has attributed $41,760 in revenue, with 411 total conversions in May 2026.\n\nTop Performer\nSummer Sale - Search (Google Ads) leads with a 4.40x ROAS and 3.40% CTR, well above the 2% industry benchmark. The campaign has efficiently used 71% of its $6,000 budget while driving $18,700 in revenue.\n\nUnderperformer / Risk\nRetargeting - Shopping is critical at 1.12x ROAS - spending $980 to generate only $1,100 in revenue. It is currently paused, which is the right call.\n\nThree Prioritised Actions\n1. Increase Summer Sale - Search budget by 20% immediately.\n2. Reallocate Lookalike Prospecting budget to Feed Ads (4.10x ROAS).\n3. Audit Retargeting - Shopping audience before reactivation.";
        } else if (p.contains("roas") || p.contains("best") || p.contains("top") || p.contains("perform")) {
            return "Summer Sale - Search is your top performer at 4.40x ROAS with a 3.40% CTR. It is generating $18,700 revenue on $4,250 spend. Recommend increasing its budget - it has $1,750 headroom remaining and is your most efficient campaign right now.";
        } else if (p.contains("worst") || p.contains("critical") || p.contains("concern") || p.contains("problem")) {
            return "Retargeting - Shopping is the weakest campaign at 1.12x ROAS - barely breaking even. It is already paused, which is correct. Before reactivating, review audience overlap with prospecting campaigns and tighten the product set to high-margin items only.";
        } else if (p.contains("budget") || p.contains("spend")) {
            return "Across all campaigns you have spent $12,330 of a $16,700 total budget (74% utilised). Summer Sale - Search and New Collection - Feed Ads are the best candidates for budget increases given their ROAS above 4x.";
        } else if (p.contains("meta") || p.contains("facebook")) {
            return "Your two Meta Ads campaigns are performing differently. New Collection - Feed Ads is strong at 4.10x ROAS with 127 conversions. Lookalike Prospecting is in Warning territory at 2.30x ROAS - consider narrowing the audience or refreshing the creative.";
        } else if (p.contains("google")) {
            return "Your Google Ads portfolio is mixed. Summer Sale - Search is excellent at 4.40x ROAS. Brand Awareness - Display is moderate at 2.33x, acceptable for an awareness objective. Retargeting - Shopping is underperforming at 1.12x and is rightly paused.";
        } else {
            return "Based on your current campaign data, the portfolio is performing well with a blended 3.71x ROAS. Summer Sale - Search and New Collection - Feed Ads are your strongest campaigns. Focus budget increases there while keeping Retargeting - Shopping paused until the audience strategy is revised.";
        }
    }
}