# SpotOn – Monetization & Business Logic

This document summarizes how monetization is wired through the app. All
pricing lives in **one file** so it can be tweaked by the product team without
a widespread code change:

```
app/src/main/java/com/example/data/model/MonetizationModels.kt  → MonetizationConfig
```

## 1. Free Tier (fully usable, no daily ads)
- Unlimited expense logs
- Daily + monthly spending overviews
- CSV export (always free, **no ad**)
- Basic statistics: totals, categories, simple charts, daily trend line
- Up to **3 spending goals**
- Offline mode (100% works without network)
- **No banner ads** in the daily UI
- PDF export triggers a short (5-second) sponsor interstitial, then the file is shared

## 2. Premium Subscription
Price band **€1.49 – €2.49/month**. Defaults are configurable:

| Plan | Price | Billing |
|------|-------|---------|
| Premium Monthly | €1.99/mo | Auto-renewing |
| Premium Annual | €14.99/yr | ~€1.25/mo equivalent |
| Lifetime | €9.99 | One-time |

Unlocks:
- AI Insights (monthly recommendations, health forecast, saving tips)
- Advanced statistics: heatmap, category breakdowns, trends
- PDF export (no ad, no wait)
- Cloud sync (cross-device, encrypted)
- Up to **10 goals**
- Premium themes (Cyber Neon, Luxe Gold, Minimal OLED)
- Priority support

## 3. Business Plan
€4.99/month — includes everything in Premium plus:
- Mini-dashboard for bars/shops
- Multi-user staff logging (shift tags)
- Category-level analytics
- Monthly business audit & tax report export

## 4. One-Time Add-On Packs
- Alcohol Insights Pack — €1.49
- Smoking Reduction Pack — €1.49
- Monthly Report Pack — €0.99

Add-ons are **standalone** — you don't need Premium to buy them. Premium
subscribers get all add-ons included for free
(`UserSubscriptionState.hasAddon`).

## 5. Referral System (global, instant rewards)
| Referrals | Reward |
|-----------|--------|
| 3 friends | **1 month Premium** – activates instantly |
| 10 friends | **Lifetime Premium** – activates instantly |

- Every new user who enters a friend's code gets a **7-day Premium bonus**.
- Anti-fraud: self-referral blocked client-side and server-side; duplicate code
  use blocked; each `(referrer, referred)` pair stored idempotently in
  `referrals/{referrerId_referredId}`.
- Rewards award immediately on the device (offline-safe), then sync to the
  backend when network returns.

Sharing is via deep-link `https://spoton.app/ref/<CODE>` or plain code entry
in **Profile → Refer friends**.

## 6. Ads (minimal & ethical)
- No banner ads anywhere.
- No interstitials in the daily logging, timeline, or dashboard flow.
- **Only** when a free user taps *Generate PDF*: a 5-second sponsor card
  appears; after it completes, the PDF is shared. Premium/Business skip it.
- CSV / JSON / clipboard copy: **zero ads**, always.

## 7. Where things live

### Client (Android / Jetpack Compose)
| Path | Purpose |
|------|---------|
| `data/model/MonetizationModels.kt` | All pricing, limits, feature flags, tier enum |
| `data/util/CloudSyncService.kt` | Batched Firestore sync with offline queue |
| `data/util/ReferralBackendService.kt` | Server-authoritative referral recording |
| `data/util/StripePaymentService.kt` | Simulated Stripe client (replace with real SDK in prod) |
| `data/util/PdfReportGenerator.kt` | Premium PDF report rendering |
| `data/repository/ExpenseRepository.kt` | All monetization state, entitlement checks, referral rules |
| `ui/viewmodel/SpotOnViewModel.kt` | Exposes monetization state to UI |
| `ui/components/SpotOnPaywall.kt` | Reusable paywall content (header, tier cards, add-ons) |
| `ui/screens/PaywallModal.kt` | Modal wrapper around the paywall |
| `ui/screens/ReferralSheet.kt` | Referral link, code entry, progress, milestones |
| `ui/screens/AddonPacksSheet.kt` | Standalone add-on store |
| `ui/screens/BusinessDashboardSheet.kt` | Business mini-dashboard, gated behind `isBusiness` |
| `ui/screens/ExportScreen.kt` | CSV (free) vs PDF (Premium or ad) flow |
| `ui/components/InterstitialAdDialog.kt` | The single, PDF-only interstitial |
| `ui/components/GoalManagerDialog.kt` | Enforces goal limits per tier |
| `ui/theme/Theme.kt` | Premium themes (Neon/Gold/OLED) |

### Backend (Firebase)
| Path | Purpose |
|------|---------|
| `backend/firestore/firestore.rules` | Security rules for user/profile/referral docs |
| `backend/firestore/schema.md` | Collection layout |
| `backend/functions/index.js` | Stripe webhook + `creditReferral` callable |

## 8. Feature gating rules
Every gated UI element checks `UserSubscriptionState` properties:

```kotlin
subscriptionState.isPremium                // Premium monthly/yearly/lifetime?
subscriptionState.isBusiness               // Business plan?
subscriptionState.hasAddon(AddonPack.XXX)  // Owns add-on (or premium = true)
subscriptionState.maxGoalsAllowed          // 3 free / 10 premium / 25 business
subscriptionState.canExportPdf             // premium || business
subscriptionState.canViewAiInsights        // premium || business
subscriptionState.canViewHeatmaps          // premium || business
subscriptionState.canUseCloudSync          // premium || business
subscriptionState.canViewAdvancedStats     // premium || business
subscriptionState.seesAdsOnPdfExport       // !premium && !business (true = ad)
```

**Never** block core functionality for free users (logging, budgets, CSV,
stats, timeline, achievements, offline).

## 9. Changing prices
1. Edit `MonetizationConfig.PRICE_*` constants.
2. Update the matching Stripe price IDs in `backend/functions/index.js`
   (`tierFromPriceId`, `grantOneTimePurchase`).
3. UI automatically reflects the new numbers — paywall cards, CTAs, add-on
   rows all read from the config.

## 10. Improvements baked into this iteration
- Added **cloud sync service** with offline queue, exponential backoff, and
  automatic enable when a subscription goes active.
- Added **server-side referral enforcement** (idempotent, anti-self-referral,
  anti-double-redeem) via Firebase Callable Function + Firestore rules.
- Added **Stripe webhook** to flip tiers/cancel when Stripe reports changes —
  critical for subscription renewal/cancel reliability.
- Added **instant reward grants** for referrals (works offline, syncs later).
- Added **feature-gate helpers** on `UserSubscriptionState` so UI code is
  declarative instead of checking `tier ==` everywhere.
- Gated **heatmap** (advanced stats) behind Premium with a clear locked-card
  CTA; daily trend line + category split remain free (per spec).
- Centralized prices in `MonetizationConfig` to make A/B testing trivial.
- Kept CSV export 100% free and ad-free per spec.
