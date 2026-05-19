# AdSight AI — SIT708 HD Task 8.2

**AI-powered marketing intelligence for Android**  
*Deakin University | SIT708 Mobile Application Development | Student: s225616844*

---

## Overview

AdSight AI delivers on-demand, natural-language performance analysis for Meta Ads and Google Ads campaigns. Campaign metrics are stored locally in a Room database; **Gemini 1.5 Flash** generates all AI insights, reports, and Q&A responses via a secure REST call.

---

## Tech Stack

| Layer | Technology |
|---|---|
| IDE | Android Studio 2025.3.1 Patch 1+ |
| Language | Java 17 |
| Architecture | MVVM + Repository pattern |
| AI Model | Gemini 1.5 Flash (Google AI Studio) |
| LLM Mode | **Hybrid** — Device UI + Remote inference |
| Local DB | Room 2.6.1 |
| Networking | OkHttp 4.12.0 + Gson 2.11.0 |
| Min SDK | API 31 (Android 12) |
| Target SDK | API 35 (Android 15) |
| Compile SDK | API 36 (Android 16) |
| Back nav | `OnBackPressedCallback` (predictive-back compatible) |

---

## Why Gemini instead of on-device Llama 3.2?

The approved Task 4.0 proposal specified on-device Llama 3.2 3B. During implementation, this proved unfeasible for the prototype:

- Llama 3.2 3B (quantised) requires **~2.2 GB** of device storage and **8 GB RAM** at runtime
- Neither the API 35 nor API 36 emulator can satisfy these requirements
- No physical device with sufficient RAM was available for consistent testing

The task explicitly permits **Hybrid mode** ("device UI + remote inference"). Gemini 1.5 Flash was chosen as a direct replacement:
- Free tier: 60 requests/min, 1,500 requests/day
- Comparable or superior instruction-following quality
- No storage overhead; works on any Android emulator
- Same integration pattern (prompt in → structured response out)

This decision is documented here and will be addressed in the 10-minute presentation.

---

## Screens

| Screen | Class | Purpose |
|---|---|---|
| Dashboard | `DashboardActivity` | Campaign list with ROAS / CTR / Spend KPIs and health badges |
| Campaign Detail | `CampaignDetailActivity` | Full metrics + Gemini health analysis per campaign |
| Portfolio Report | `AIReportActivity` | Executive-level AI report across all campaigns |
| Ask AI (Q&A) | `QAActivity` | Chat interface — ask anything about your campaigns |

---

## Setup

### 1. Prerequisites
- Android Studio 2025.3.1 Patch 1 or later
- JDK 17
- Gradle 8.9 (auto-downloaded via wrapper)

### 2. Get a free Gemini API key
1. Go to [https://aistudio.google.com/app/apikey](https://aistudio.google.com/app/apikey)
2. Sign in with your Google account → **Create API key**
3. Copy the key

### 3. Add the API key
Open:
```
app/src/main/java/com/adsight/ai/data/repository/GeminiRepository.java
```
Replace line:
```java
private static final String GEMINI_API_KEY = "YOUR_GEMINI_API_KEY";
```
with your actual key.

### 4. Build & Run
```bash
git clone <your-repo-url>
cd AdSightAI
# Open in Android Studio → Build → Run
# Test on API 35 emulator AND API 36 emulator
```

---

## Project Structure

```
AdSightAI/
├── app/src/main/
│   ├── java/com/adsight/ai/
│   │   ├── data/
│   │   │   ├── model/          Campaign.java, QAMessage.java
│   │   │   ├── local/          AppDatabase.java, CampaignDao.java, DatabaseSeeder.java
│   │   │   └── repository/     CampaignRepository.java, GeminiRepository.java
│   │   └── ui/
│   │       ├── dashboard/      DashboardActivity + ViewModel + CampaignAdapter
│   │       ├── detail/         CampaignDetailActivity + ViewModel
│   │       ├── report/         AIReportActivity + ViewModel
│   │       └── qa/             QAActivity + ViewModel + MessageAdapter
│   └── res/
│       ├── layout/             6 layout XML files
│       ├── drawable/           4 shape drawables
│       └── values/             colors.xml, strings.xml, themes.xml
```

---

## Data Note

Campaign data is seeded from `DatabaseSeeder.java` (5 realistic mock campaigns — 3 Google Ads, 2 Meta Ads). In production, this would connect to **Meta Marketing API v20** and **Google Ads API v17** via OAuth 2.0.

---

## Android 16 Compatibility

All activities use `OnBackPressedCallback` via `getOnBackPressedDispatcher()`. The deprecated `onBackPressed()` is not used anywhere in the project.

---

## LLM Declaration

AI assistance (Claude by Anthropic) was used for code scaffolding and structuring boilerplate. The app concept, problem definition, architecture decisions, and feature design are the student's own work.

---

## Testing Targets

- ✅ API 35 emulator (Android 15) — primary test target
- ✅ API 36 emulator (Android 16) — secondary test target (back nav compatibility)
