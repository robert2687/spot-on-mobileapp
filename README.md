# SpotOn: Privacy-First Alcohol & Tobacco Spending Tracker

A production-grade Android application built with **Kotlin**, **Jetpack Compose**, and **Material Design 3** that helps users track, analyze, and manage their alcohol and tobacco spending with privacy, gamification, and AI-powered receipt scanning.

## 📱 Project Overview

**SpotOn** is a comprehensive expense tracking application specifically designed for alcohol and tobacco products. It combines modern Android architecture (MVVM, Repository pattern), reactive state management (Kotlin Coroutines + Flow), local-first data persistence (Room), and advanced features like:

- **AI-Powered Receipt Scanning** — Google Gemini 2.5 Flash OCR with heuristic fallback
- **Spending Analytics & Forecasting** — 30-day trends, category breakdowns, health scoring
- **Gamification System** — Achievement tiers (Bronze/Silver/Gold/Diamond) across streaks, budgets, and tracking categories
- **Monetization Framework** — Subscription tiers, add-on packs, referral system, and simulated Stripe payments
- **Multi-Language Support** — English, Slovak, German, Spanish (via centralized string manager)
- **Budget Management & Goals** — Set spending targets with smart notifications
- **Soft-Delete & Undo System** — Recover accidentally deleted expenses within 30 days
- **CSV & PDF Export** — Generate detailed spending reports
- **Business Mode** — Staff member tracking and business-level analytics
- **Theme System** — 4 distinct theme palettes (Dark Emerald, Cyber Neon, Luxe Gold, Minimal OLED) with dark mode variants

---

## 📊 Project Statistics

| Metric | Count |
|--------|-------|
| **Total Kotlin Lines** | 14,192 |
| **Main Application Code (Kotlin)** | 13,920 |
| **Test Code (Kotlin)** | 250 |
| **Kotlin Source Files** | 33 |
| **Test Files** | 4 |
| **XML Resources** | 45+ |
| **Gradle Build Files** | 3 |
| **Packages** | 11 |

---

## 🎯 Core Features

### 1. **Dashboard Screen**
Real-time spending overview with category breakdown, current month total, and quick statistics. Displays visual budget usage indicators and monthly comparison trends.

### 2. **Timeline View**
Chronological expense listing with date grouping, soft-delete capability, and quick-access undo banner. Supports filtering by category and date range.

### 3. **AI Receipt Scanner**
Powered by Google Gemini 2.5 Flash (`gemini-2.5-flash`). Extracts product name, quantity, price, and total from receipt images. Falls back to heuristic parsing if AI fails. Results are auto-populated into the expense form.

### 4. **Spending Insights Engine**
Advanced analytics module computing:
- 30-day trend analysis with projection to end-of-month
- Category-wise spending breakdown
- Spending health score (Good/Fair/Warning/Critical)
- Budget adherence percentage
- Heatmap visualization of spending patterns

### 5. **Budget & Goal Manager**
Users can:
- Set monthly spending limits per category
- Define custom spending goals
- Receive alerts when nearing or exceeding budgets
- Track progress against goals with visual indicators

### 6. **Gamification System**
Achievement tiers unlock based on:
- **Streak Achievements** — Consecutive days of tracking
- **Budget Achievements** — Spending control milestones
- **Tracking Achievements** — Total expenses logged
- Tier progression: Bronze → Silver → Gold → Diamond with rewards

### 7. **Monetization Framework**
- **Subscription Tiers** — Free, Premium, Pro plans with feature gates
- **Add-On Packs** — Monthly/Yearly theme, advanced reports, family mode
- **Referral System** — Earn credits by inviting friends
- **Simulated Stripe Payment** — Card validation, brand detection, Luhn algorithm

### 8. **Multi-Language Localization**
Centralized `Localization.kt` with translations for English, Slovak, German, and Spanish across all UI strings, notifications, and labels.

### 9. **Business Mode**
Allows tracking of business expenses with:
- Staff member expense assignment
- Business-level analytics dashboard
- Bulk expense categorization
- Report generation by staff member

### 10. **Export & Reporting**
Generate:
- **CSV Export** — Compatible with Excel, Google Sheets
- **PDF Export** — Formatted reports with charts and category breakdowns
- **JSON Export** — For data portability and backup

### 11. **Theme System**
Four distinct theme palettes with Material Design 3 support:
- **Dark Emerald** — Cool, professional tones
- **Cyber Neon** — Bold, vibrant colors
- **Luxe Gold** — Warm, premium aesthetics
- **Minimal OLED** — Pure blacks, minimal contrast (battery-optimized)

Each theme available in light and dark variants.

### 12. **Privacy & Security**
- **PIN Lock** — Optional device-level protection
- **Local-First Data** — All data stored locally in Room database
- **No Cloud Sync** — User data never leaves the device (opt-in Firebase AppCheck for security)
- **Soft-Delete** — 30-day recovery window before permanent deletion
- **Data Extraction Rules** — Compliant with Android data security framework

---

## 🏗️ Architecture

### MVVM + Repository Pattern

```
View Layer (Jetpack Compose UI)
    ↓ (Events, User Input)
ViewModel (SpotOnViewModel)
    ↓ (Uses)
Repository (ExpenseRepository)
    ↓ (Queries, Updates)
Data Layer (Room DB, SharedPreferences, APIs)
```

**Key Components:**

- **MainActivity** — Single-activity Compose UI orchestrator with tab navigation and modal management
- **SpotOnViewModel** (761 lines) — Central state holder using StateFlow, manages navigation, modals, form state, calculations
- **ExpenseRepository** — Business logic, persistence, CSV/PDF generation, achievements, referrals
- **SpotOnDatabase** — Room database with soft-delete support and seed data (22 sample events)
- **ExpenseDao** — Query interface for CRUD operations
- **GoogleAiReceiptService** — Gemini OCR with fallback heuristics
- **AiInsightsEngine** — Spending analysis, projections, health scoring
- **StripePaymentService** — Simulated payment processing

**State Management:**
- Kotlin Coroutines (`launch`, `async`) for async operations
- Flow/StateFlow for reactive, observable state
- Centralized ViewModel reduces prop-drilling in Compose

---

## 📁 Project Structure

```
spot-on-mobileapp/
├── app/
│   ├── build.gradle.kts                     # App build configuration
│   ├── proguard-rules.pro                   # ProGuard/R8 rules for release builds
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml          # App permissions, activities, services
│   │   │   ├── java/com/example/
│   │   │   │   ├── MainActivity.kt          # Compose entry point, tab navigation
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/
│   │   │   │   │   │   ├── ExpenseDao.kt    # Room DAO for CRUD
│   │   │   │   │   │   └── SpotOnDatabase.kt # Room database definition
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── ExpenseEvent.kt    # Room entity, data models
│   │   │   │   │   │   └── MonetizationModels.kt # Subscription, theme, goal models
│   │   │   │   │   ├── repository/
│   │   │   │   │   │   └── ExpenseRepository.kt # Business logic, persistence
│   │   │   │   │   └── util/
│   │   │   │   │       ├── AiInsightsEngine.kt # Analytics & forecasting
│   │   │   │   │       ├── GoogleAiReceiptService.kt # Gemini OCR (554 lines)
│   │   │   │   │       ├── StripePaymentService.kt # Payment processing (314 lines)
│   │   │   │   │       └── PdfReportGenerator.kt # PDF export
│   │   │   │   ├── ui/
│   │   │   │   │   ├── components/           # Reusable Compose components
│   │   │   │   │   │   ├── BudgetDialog.kt
│   │   │   │   │   │   ├── GoalManagerDialog.kt
│   │   │   │   │   │   ├── InterstitialAdDialog.kt
│   │   │   │   │   │   ├── SpotOnPaywall.kt
│   │   │   │   │   │   ├── StripePaymentSheet.kt
│   │   │   │   │   │   └── TopAppBar.kt
│   │   │   │   │   ├── screens/              # Full-screen Compose layouts
│   │   │   │   │   │   ├── DashboardScreen.kt
│   │   │   │   │   │   ├── TimelineScreen.kt
│   │   │   │   │   │   ├── InsightsScreen.kt
│   │   │   │   │   │   ├── ExportScreen.kt
│   │   │   │   │   │   ├── QuickAddSheet.kt
│   │   │   │   │   │   ├── ReceiptScannerSheet.kt
│   │   │   │   │   │   ├── SettingsSheet.kt
│   │   │   │   │   │   ├── PaywallModal.kt
│   │   │   │   │   │   ├── ReferralSheet.kt
│   │   │   │   │   │   ├── BusinessDashboardSheet.kt
│   │   │   │   │   │   ├── AddonPacksSheet.kt
│   │   │   │   │   │   └── PinLockScreen.kt
│   │   │   │   │   ├── theme/
│   │   │   │   │   │   ├── Color.kt          # 4 color schemes + category colors
│   │   │   │   │   │   ├── Theme.kt          # Material 3 theme switcher
│   │   │   │   │   │   └── Type.kt           # Typography definitions
│   │   │   │   │   ├── util/
│   │   │   │   │   │   └── Localization.kt   # Multi-language string maps
│   │   │   │   │   └── viewmodel/
│   │   │   │   │       └── SpotOnViewModel.kt # Central ViewModel (761 lines)
│   │   │   ├── res/
│   │   │   │   ├── drawable/                 # App icons, vectors
│   │   │   │   ├── mipmap-*                  # App launcher icons
│   │   │   │   ├── values/
│   │   │   │   │   ├── colors.xml
│   │   │   │   │   ├── strings.xml
│   │   │   │   │   └── themes.xml
│   │   │   │   └── xml/
│   │   │   │       ├── backup_rules.xml
│   │   │   │       └── data_extraction_rules.xml
│   │   ├── test/                             # Unit & Robolectric tests
│   │   │   └── java/com/example/
│   │   │       ├── ExampleUnitTest.kt
│   │   │       ├── ExampleRobolectricTest.kt
│   │   │       ├── SpotOnDomainTest.kt
│   │   │       └── GreetingScreenshotTest.kt # Roborazzi screenshot test
│   │   └── androidTest/                      # Instrumented tests (device/emulator)
│   │       └── java/com/example/
│   │           └── ExampleInstrumentedTest.kt
│   └── src/main/res/                         # Android resources
├── build.gradle.kts                          # Root build configuration
├── settings.gradle.kts                       # Module settings
├── gradle/
│   ├── libs.versions.toml                    # Centralized dependency versions
│   └── wrapper/
│       ├── gradle-wrapper.jar                # Gradle 9.3.1
│       └── gradle-wrapper.properties
├── gradlew                                   # Unix build wrapper
├── gradlew.bat                               # Windows build wrapper
└── README.md                                 # This file
```

---

## 🛠️ Technical Requirements

| Requirement | Specification |
|-------------|---------------|
| **Language** | Kotlin 2.2.10 |
| **Min SDK** | API 24 (Android 7.0 Nougat) |
| **Target SDK** | API 36 (Android 15) |
| **Compile SDK** | API 36 |
| **Java Compatibility** | Java 11 |
| **Architecture Pattern** | MVVM + Repository |
| **UI Framework** | Jetpack Compose (100%) |
| **Build System** | Gradle 9.3.1 with AGP 9.1.1 |
| **Database** | Room 2.6.1 (SQLite) |
| **Networking** | Retrofit 2.11.0 + OkHttp 4.12.0 + Moshi |
| **State Management** | Coroutines + Flow/StateFlow |
| **Image Processing** | Firebase AI (Gemini) |
| **Security** | Firebase AppCheck (RecaptchaV2) |
| **Design System** | Material Design 3 |
| **Plugin System** | KSP 2.3.5 (Room code generation) |

---

## 📦 Key Dependencies

### UI & Compose
```
androidx.compose.bom:2025.01.00
androidx.compose.ui:ui, ui:tooling-preview, material.icons.*
androidx.compose.material3:material3
androidx.activity:activity-compose
androidx.lifecycle:lifecycle-runtime-compose, lifecycle-viewmodel-compose
```

### Data & Persistence
```
androidx.room:room-runtime, room-ktx
androidx.datastore:datastore-preferences (commented, available for future use)
```

### Networking & Serialization
```
com.squareup.retrofit2:retrofit
com.squareup.okhttp3:okhttp, okhttp:logging-interceptor
com.squareup.moshi:moshi-kotlin
```

### Kotlin & Coroutines
```
org.jetbrains.kotlinx:kotlinx-coroutines-core, kotlinx-coroutines-android
org.jetbrains.kotlin:kotlin-stdlib, kotlin-reflect
```

### Firebase & AI
```
com.google.firebase:firebase-bom:33.1.0
com.google.firebase:firebase-ai (Gemini)
com.google.firebase:firebase-appcheck-recaptcha
```

### Testing
```
junit:junit:4.13.2
androidx.test.ext:junit:1.1.5
androidx.test.espresso:espresso-core:3.5.1
org.robolectric:robolectric:4.12.2 (Robolectric for unit tests)
com.github.takahirom:roborazzi:1.9.0 (Screenshot testing)
```

---

## 🚀 Setup & Installation

### Prerequisites

1. **Java Development Kit (JDK) 11+**
   ```bash
   java -version  # Should output Java 11 or higher
   ```

2. **Android Studio Hedgehog (2023.1.1) or later**
   - Download from: https://developer.android.com/studio
   - Install Android SDK with min API 24

3. **Git**
   ```bash
   git clone https://github.com/robert2687/spot-on-mobileapp.git
   cd spot-on-mobileapp
   ```

### Configuration

#### 1. Set Up Google Gemini API Key

The app uses Firebase AI (Google Gemini 2.5 Flash) for receipt OCR. You need a Gemini API key.

**Step 1: Get your API key**
- Go to https://makersuite.google.com/app/apikey
- Create a new API key
- Copy the key

**Step 2: Configure the Secrets Gradle Plugin**

Create `.env` file in the project root:

```bash
# .env
GEMINI_API_KEY=your-actual-api-key-here
```

Create `.env.example` for version control:

```bash
# .env.example
GEMINI_API_KEY=your_gemini_api_key_here
```

Add to `.gitignore`:

```
.env
local.properties
```

The `Secrets Gradle Plugin` will automatically inject `GEMINI_API_KEY` as `BuildConfig.GEMINI_API_KEY` during build.

**Step 3: Verify in code**

In `GoogleAiReceiptService.kt`:
```kotlin
val apiKey = BuildConfig.GEMINI_API_KEY
```

### Building the App

#### Option 1: Android Studio (GUI)

1. **Open the project:**
   - File → Open → Select `spot-on-mobileapp` directory
   - Android Studio will automatically download dependencies (first build may take 5-10 minutes)

2. **Run on emulator:**
   - Device Manager → Create virtual device (API 30+ recommended)
   - Run → Run 'app' (Shift+F10)

3. **Build release APK:**
   - Build → Build Bundle(s) / APK(s) → Build APK(s)
   - Output: `app/build/outputs/apk/debug/app-debug.apk`

#### Option 2: Command Line

**Debug build:**
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

**Release build:**
```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

**Install on connected device/emulator:**
```bash
./gradlew installDebug
```

**Run tests:**
```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest

# Screenshot tests (Roborazzi)
./gradlew testDebug --info
```

**Clean build:**
```bash
./gradlew clean && ./gradlew assembleDebug
```

---

## 📱 Navigation & Screens

### Main Navigation Flow

```
MainActivity (Tab Navigation)
├── Dashboard (Home Tab)
│   ├── Overview Stats
│   ├── Quick Add Button
│   └── Category Breakdown
├── Timeline (Timeline Tab)
│   ├── Expense List (grouped by date)
│   ├── Soft-Delete & Undo
│   └── Filter Options
├── Insights (Analytics Tab)
│   ├── 30-Day Trend Chart
│   ├── Spending Health Score
│   ├── Budget Progress
│   └── Category Heatmap
└── Export (Settings Tab)
    ├── Export CSV/PDF/JSON
    ├── Settings Panel
    ├── Theme Selector
    └── Account/Subscription

Modal Overlays:
├── QuickAddSheet (Add expense form)
├── ReceiptScannerSheet (Gemini OCR)
├── SettingsSheet (Preferences)
├── PaywallModal (Monetization)
├── ReferralSheet (Referral program)
├── BusinessDashboardSheet (Business mode)
├── AddonPacksSheet (In-app purchases)
├── BudgetDialog (Budget management)
├── GoalManagerDialog (Spending goals)
└── PinLockScreen (Security)
```

---

## 🧪 Testing

### Unit Tests (Local)
Located in `app/src/test/java/com/example/`

**Files:**
- `ExampleUnitTest.kt` — Example test cases
- `ExampleRobolectricTest.kt` — Android-specific unit tests using Robolectric
- `SpotOnDomainTest.kt` — Business logic tests
- `GreetingScreenshotTest.kt` — Roborazzi screenshot comparison tests

**Run all unit tests:**
```bash
./gradlew test
```

**Run specific test class:**
```bash
./gradlew test --tests com.example.ExampleUnitTest
```

### Instrumented Tests (Device/Emulator)
Located in `app/src/androidTest/java/com/example/`

**Files:**
- `ExampleInstrumentedTest.kt` — Device-level integration tests

**Run instrumented tests:**
```bash
./gradlew connectedAndroidTest
```

### Screenshot Tests (Roborazzi)
Automated screenshot comparison for UI regression detection.

```bash
./gradlew testDebug  # Generate screenshots
```

### ProGuard/R8 Verification
The `app/proguard-rules.pro` ensures critical classes are preserved during release builds:

```bash
./gradlew assembleRelease
# Generated mapping: app/build/outputs/mapping/release/mapping.txt
```

---

## 🔒 Privacy & Data Storage

### Data Storage Strategy

- **Local-First:** All expense data stored locally in Room database (SQLite)
- **No Cloud Sync (by default):** User data never leaves the device
- **Soft-Delete:** Deleted expenses retained for 30 days, recoverable via Undo
- **Encrypted Preferences:** SharedPreferences used for settings, subscription state, goals (can be encrypted with EncryptedSharedPreferences)

### Data Persistence
- **Room Database:** `app/build/android/local_data/spot_on.db`
- **SharedPreferences:** `SharedPreferenceManager` (app-specific storage)
- **Optional Remote Backup:** Firebase AppCheck for secure initialization only

### User Controls
- **PIN Lock:** Optional device-level protection (in-app)
- **Data Export:** CSV, PDF, JSON for user portability
- **Data Deletion:** Permanent deletion after 30-day soft-delete window
- **Permissions:** Only camera (for receipt scanning), minimal required

### Security Best Practices
- ✅ Proguard/R8 obfuscation in release builds
- ✅ Firebase AppCheck (RecaptchaV2) for API protection
- ✅ No sensitive data in logs
- ✅ Secure WebView settings
- ✅ Network security via TLS 1.2+

---

## 💳 Monetization Configuration

### Subscription Tiers

| Plan | Price | Features |
|------|-------|----------|
| **Free** | Free | Basic tracking, 5 expenses/month, Dashboard, Timeline |
| **Premium** | $4.99/mo | Unlimited tracking, AI Receipt Scanning, Insights, Budget Mgmt |
| **Pro** | $9.99/mo | Premium + Business Mode, Staff Tracking, Advanced Reports |

### Add-On Packs

| Pack | Price | Features |
|------|-------|----------|
| **Theme Pack** | $1.99/mo | All 4 themes + new seasonal releases |
| **Reports Pro** | $2.99/mo | PDF/Excel export, scheduled reports, custom branding |
| **Family Mode** | $4.99/mo | Multiple user profiles, shared budgets, family analytics |

### Referral System
- Earn **$5 credit** per successful referral
- Share referral link in-app
- Redeem credits for Premium months or add-ons
- Capped at $100 credit/month per user

### Payment Processing
- **Simulated Stripe Integration** (`StripePaymentService.kt`)
- Card brand detection (Visa, Mastercard, Amex)
- Luhn algorithm validation
- Test card: `4242-4242-4242-4242` (Mock)

**Note:** For production, integrate the real Stripe SDK.

---

## 🎮 Gamification System

### Achievement Tiers

| Tier | Unlock Condition | Reward |
|------|------------------|--------|
| **Bronze** | 10 expenses tracked | 5 bonus theme unlock |
| **Silver** | 50 expenses + 7-day streak | 10 bonus theme unlock, exclusive Silver badge |
| **Gold** | 100 expenses + 14-day streak + budget adherence | 20 bonus theme unlock, Gold badge, premium feature trial |
| **Diamond** | 200 expenses + 30-day streak + all budgets met | Ultimate badge, lifetime Premium discount |

### Streak System
- Track consecutive days of expense logging
- Streaks reset after 7-day gap
- Display in Dashboard with visual indicator

### Budget Achievements
- Unlock when spending < budget for entire month
- Track across categories
- Cumulative progress visualization

---

## 🌐 Localization

Supported languages: **English (EN)**, **Slovak (SK)**, **German (DE)**, **Spanish (ES)**

All strings defined in `Localization.kt`:

```kotlin
object SpotOnStrings {
    fun getString(key: String, language: String = "EN"): String {
        // Maps language to string resources
    }
}
```

**Usage in Compose:**
```kotlin
Text(text = SpotOnStrings.getString("dashboard_title", userLanguage))
```

Add new language by extending the maps in `Localization.kt`.

---

## 🐛 Troubleshooting

### Build Issues

**Problem:** `error: Unresolved reference: BuildConfig.GEMINI_API_KEY`
```
Solution: Ensure .env file exists in project root with GEMINI_API_KEY=your-key
Rebuild: ./gradlew clean build
```

**Problem:** `Gradle sync failed`
```
Solution: 
1. File → Sync Now (Android Studio)
2. Or: ./gradlew --refresh-dependencies
```

**Problem:** Tests fail with `Robolectric` error
```
Solution: ./gradlew testDebug --stacktrace
(Ensure Robolectric 4.12.2+ is installed)
```

### Runtime Issues

**Problem:** `Receipt scanner not working`
```
Solution:
1. Verify Gemini API key in .env
2. Check internet connection
3. Review GoogleAiReceiptService.kt fallback heuristics
```

**Problem:** App crashes on PI n-lock screen**
```
Solution:
1. Verify PIN validation in PinLockScreen.kt
2. Check SharedPreferences for PIN storage
3. Ensure correct digit input handling
```

---

## 📚 Documentation Links

- **Android Jetpack Compose:** https://developer.android.com/jetpack/compose
- **Room Database:** https://developer.android.com/training/data-storage/room
- **Retrofit Networking:** https://square.github.io/retrofit/
- **Kotlin Coroutines:** https://kotlinlang.org/docs/coroutines-overview.html
- **Firebase AI (Gemini):** https://firebase.google.com/docs/ml/generative-ai
- **Material Design 3:** https://m3.material.io/

---

## 📝 License

This project is part of the SpotOn application ecosystem. Copyright © 2024. All rights reserved.

---

## 🤝 Contributing

For bug reports, feature requests, or contributions:

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit changes: `git commit -m "Add your feature"`
4. Push to branch: `git push origin feature/your-feature`
5. Open a Pull Request

---

## 👨‍💻 Development Team

Built and maintained by **AI Studio** (a NinjaTech initiative).

---

## 📞 Support

For issues or questions, open a GitHub Issue or contact: support@aistudio.ai

---

**Last Updated:** August 2024  
**Build Status:** ✅ Ready for Development  
**API Compatibility:** Android 7.0+ (API 24+)

