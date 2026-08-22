# SpotOn – Backend Schema (Firestore)

All collection/document paths used by `CloudSyncService` and `ReferralBackendService`.

```
users/{userId}
 ├── profile                         (document)
 │    ├── tier                 string  "FREE" | "PREMIUM_MONTHLY" | "PREMIUM_YEARLY" | "PREMIUM_LIFETIME" | "BUSINESS"
 │    ├── expiresAt            int     epoch ms, null for lifetime/free
 │    ├── purchasedAddons      string[]  addon ids: ["addon_alcohol", "addon_smoking", "addon_report"]
 │    ├── referralCode         string  "SPOTON-XXXX"
 │    ├── referralCount        int
 │    ├── claimed1MonthReferral  bool
 │    ├── claimedLifetimeReferral bool
 │    ├── activeTheme          string  theme id
 │    ├── businessName         string
 │    ├── activeStaffName      string
 │    ├── lastCloudSyncAt      int
 │    ├── stripeCustomerId     string  (optional)
 │    └── referredBy           string? userId of referrer (for fraud/audit)
 │
 ├── events/{eventId}           ExpenseEvent documents
 │    └── (see com.example.data.model.ExpenseEvent)
 │
 └── staff/{staffId}            (Business plan only)
      ├── name, role, shiftLogsCount, etc.

referrals/{referrerId_referredId}
 ├── referrerUserId   string
 ├── referredUserId   string
 ├── codeUsed         string
 ├── creditedAt       int
 └── rewardGranted    bool

subscriptions/{userId}          (mirror from Stripe webhook)
 ├── plan             string
 ├── status           "active" | "canceled" | "past_due"
 ├── currentPeriodEnd int (epoch ms)
 ├── stripeSubId      string
 └── cancelAtPeriodEnd bool
```

## Cloud Sync Behavior
- Client enqueues writes while offline; `CloudSyncService` batches them in 30s
  windows with exponential backoff (max 60s).
- Premium / Business users only — cloud sync is feature-gated by
  `UserSubscriptionState.canUseCloudSync`.
- All subscription mutations propagate to `users/{userId}` so multiple devices
  show the same tier instantly.
