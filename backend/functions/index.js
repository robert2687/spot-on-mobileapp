/**
 * SpotOn – Cloud Functions for Firebase
 *
 * Responsibilities:
 *  1. Stripe webhook handler → writes subscription state into Firestore.
 *  2. Referral reward credit (server-authoritative, fraud-resistant).
 *
 * All prices live in the client-side `MonetizationConfig` so product can
 * adjust them without a backend deploy. The server only verifies entitlements
 * and grants rewards based on counters.
 */

const functions = require("firebase-functions/v1");
const admin = require("firebase-admin");
const Stripe = require("stripe");

admin.initializeApp();
const db = admin.firestore();

const STRIPE_SECRET = functions.config().stripe?.secret || process.env.STRIPE_SECRET;
const STRIPE_WEBHOOK_SECRET = functions.config().stripe?.webhook_secret || process.env.STRIPE_WEBHOOK_SECRET;
const stripe = STRIPE_SECRET ? new Stripe(STRIPE_SECRET) : null;

// ── Stripe Webhook ──────────────────────────────────────────────────────────
exports.stripeWebhook = functions.https.onRequest(async (req, res) => {
  if (!stripe) return res.status(500).send("Stripe not configured");
  const sig = req.headers["stripe-signature"];
  let event;
  try {
    event = stripe.webhooks.constructEvent(req.rawBody, sig, STRIPE_WEBHOOK_SECRET);
  } catch (err) {
    return res.status(400).send(`Webhook Error: ${err.message}`);
  }

  const data = event.data.object;
  const customerId = data.customer;
  if (!customerId) return res.json({ received: true });

  // Look up firebase uid by stripe customer id
  const userSnap = await db.collectionGroup("profile")
    .where("stripeCustomerId", "==", customerId).limit(1).get();
  if (userSnap.empty) {
    functions.logger.warn("No firebase user for stripe customer", customerId);
    return res.json({ received: true });
  }
  const userId = userSnap.docs[0].ref.parent.parent.id;
  const userRef = db.collection("users").doc(userId);

  switch (event.type) {
    case "customer.subscription.created":
    case "customer.subscription.updated": {
      const priceId = data.items?.data?.[0]?.price?.id;
      const tier = tierFromPriceId(priceId);
      await userRef.set(
        {
          tier: tier.name,
          expiresAt: data.current_period_end ? data.current_period_end * 1000 : null,
          isBusinessModeActive: tier.business,
          isCloudSyncEnabled: true,
          isPrioritySupportEnabled: true,
        },
        { merge: true }
      );
      await db.collection("subscriptions").doc(userId).set({
        plan: tier.name,
        status: data.status,
        currentPeriodEnd: data.current_period_end * 1000,
        stripeSubId: data.id,
        cancelAtPeriodEnd: data.cancel_at_period_end || false,
      });
      break;
    }
    case "customer.subscription.deleted": {
      await userRef.set(
        { tier: "FREE", expiresAt: null, isCloudSyncEnabled: false, isPrioritySupportEnabled: false },
        { merge: true }
      );
      await db.collection("subscriptions").doc(userId).set({ status: "canceled" }, { merge: true });
      break;
    }
    case "checkout.session.completed": {
      // One-time purchases (Lifetime Premium or Add-on Packs)
      const lineItems = await stripe.checkout.sessions.listLineItems(data.id);
      for (const item of lineItems.data) {
        await grantOneTimePurchase(userId, item.price?.id || item.price.id, item.description);
      }
      break;
    }
  }

  res.json({ received: true });
});

// ── Referral reward function ────────────────────────────────────────────────
exports.creditReferral = functions.https.onCall(async (data, context) => {
  const callerUid = context.auth?.uid;
  const { code } = data || {};
  if (!callerUid || !code) throw new functions.https.HttpsError("invalid-argument", "Missing auth or code");

  const codeUpper = String(code).trim().toUpperCase();

  // Find referrer by code
  const refSnap = await db.collection("users")
    .where("referralCode", "==", codeUpper).limit(1).get();
  if (refSnap.empty) throw new functions.https.HttpsError("not-found", "Invalid referral code");
  const referrerDoc = refSnap.docs[0];
  if (referrerDoc.id === callerUid) throw new functions.https.HttpsError("permission-denied", "Own code");

  // Idempotency: check this referral pair already exists
  const rid = `${referrerDoc.id}_${callerUid}`;
  const rref = db.collection("referrals").doc(rid);
  const existing = await rref.get();
  if (existing.exists) return { ok: true, alreadyCounted: true };

  await rref.set({
    referrerUserId: referrerDoc.id,
    referredUserId: callerUid,
    codeUsed: codeUpper,
    creditedAt: Date.now(),
    rewardGranted: false,
  });

  await db.runTransaction(async (tx) => {
    const uSnap = await tx.get(referrerDoc.ref);
    const currentCount = uSnap.get("referralCount") || 0;
    const claimed1M = uSnap.get("claimed1MonthReferral") || false;
    const claimedLife = uSnap.get("claimedLifetimeReferral") || false;
    const newCount = currentCount + 1;

    const update = { referralCount: newCount };

    // 10 friends → Lifetime Premium
    if (newCount >= 10 && !claimedLife) {
      update.claimedLifetimeReferral = true;
      update.tier = "PREMIUM_LIFETIME";
      update.expiresAt = null;
      update.isCloudSyncEnabled = true;
      update.isPrioritySupportEnabled = true;
    } else if (newCount >= 3 && !claimed1M) {
      update.claimed1MonthReferral = true;
      const currentTier = uSnap.get("tier") || "FREE";
      if (currentTier === "FREE") update.tier = "PREMIUM_MONTHLY";
      const existingExpiry = uSnap.get("expiresAt") || 0;
      update.expiresAt = Math.max(existingExpiry, Date.now() + 30 * 24 * 60 * 60 * 1000);
      update.isCloudSyncEnabled = true;
      update.isPrioritySupportEnabled = true;
    }

    tx.set(referrerDoc.ref, update, { merge: true });

    // Bonus: 7 days Premium to the new user who entered the code
    const newUserRef = db.collection("users").doc(callerUid);
    tx.set(
      newUserRef,
      {
        referredBy: referrerDoc.id,
        expiresAt: Math.max(Date.now(), Date.now() + 7 * 24 * 60 * 60 * 1000),
      },
      { merge: true }
    );

    tx.update(rref, { rewardGranted: true });
  });

  return { ok: true };
});

// ── Helpers ─────────────────────────────────────────────────────────────────
function tierFromPriceId(priceId) {
  const PRICES = {
    "price_premium_monthly": { name: "PREMIUM_MONTHLY", business: false },
    "price_premium_yearly":  { name: "PREMIUM_YEARLY",  business: false },
    "price_business_monthly":{ name: "BUSINESS",        business: true  },
  };
  return PRICES[priceId] || { name: "PREMIUM_MONTHLY", business: false };
}

async function grantOneTimePurchase(userId, priceId, description) {
  const userRef = db.collection("users").doc(userId);
  if (priceId === "price_lifetime") {
    await userRef.set(
      { tier: "PREMIUM_LIFETIME", expiresAt: null, isCloudSyncEnabled: true, isPrioritySupportEnabled: true },
      { merge: true }
    );
    return;
  }
  const addonMap = {
    "price_addon_alcohol": "addon_alcohol",
    "price_addon_smoking": "addon_smoking",
    "price_addon_report":  "addon_report",
  };
  const addon = addonMap[priceId];
  if (addon) {
    await userRef.set({ purchasedAddons: admin.firestore.FieldValue.arrayUnion(addon) }, { merge: true });
  }
  functions.logger.info("One-time purchase granted", { userId, priceId, description });
}
