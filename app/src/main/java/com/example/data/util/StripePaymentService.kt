package com.example.data.util

import com.example.data.model.AddonPack
import com.example.data.model.MonetizationConfig
import com.example.data.model.SubscriptionTier
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class CardBrand(val displayName: String, val prefixes: List<String>) {
    VISA("Visa", listOf("4")),
    MASTERCARD("Mastercard", listOf("51", "52", "53", "54", "55", "22", "23", "24", "25", "26", "27")),
    AMEX("American Express", listOf("34", "37")),
    DISCOVER("Discover", listOf("6011", "65")),
    UNKNOWN("Card", emptyList());

    companion object {
        fun detect(cardNumber: String): CardBrand {
            val clean = cardNumber.replace(" ", "").replace("-", "")
            return values().firstOrNull { brand ->
                brand.prefixes.any { prefix -> clean.startsWith(prefix) }
            } ?: UNKNOWN
        }
    }
}

enum class StripePaymentMethodType {
    CARD, GOOGLE_PAY, ONE_CLICK
}

data class StripeCardInput(
    val number: String = "",
    val expiry: String = "", // MM/YY
    val cvc: String = "",
    val postalCode: String = "",
    val cardholderName: String = ""
) {
    val cleanNumber: String
        get() = number.replace(" ", "").replace("-", "")

    val isValidNumber: Boolean
        get() = cleanNumber.length in 15..16 && luhnCheck(cleanNumber)

    val isValidExpiry: Boolean
        get() {
            if (!expiry.contains("/")) return false
            val parts = expiry.split("/")
            if (parts.size != 2) return false
            val month = parts[0].toIntOrNull() ?: return false
            val year = parts[1].toIntOrNull() ?: return false
            return month in 1..12 && year >= 24
        }

    val isValidCvc: Boolean
        get() = cvc.length in 3..4 && cvc.all { it.isDigit() }

    val isValid: Boolean
        get() = isValidNumber && isValidExpiry && isValidCvc

    companion object {
        fun luhnCheck(number: String): Boolean {
            if (number.length < 13) return false
            var sum = 0
            var alternate = false
            for (i in number.length - 1 downTo 0) {
                var n = number[i].digitToIntOrNull() ?: return false
                if (alternate) {
                    n *= 2
                    if (n > 9) n = (n % 10) + 1
                }
                sum += n
                alternate = !alternate
            }
            return (sum % 10 == 0)
        }
    }
}

sealed class StripeCheckoutState {
    object Idle : StripeCheckoutState()
    data class Initializing(val targetTitle: String, val amount: Double, val currency: String) : StripeCheckoutState()
    data class Ready(
        val clientSecret: String,
        val paymentIntentId: String,
        val targetTitle: String,
        val amount: Double,
        val currency: String,
        val isSubscription: Boolean,
        val tier: SubscriptionTier?,
        val addon: AddonPack?
    ) : StripeCheckoutState()
    object Processing : StripeCheckoutState()
    data class Success(
        val transactionId: String,
        val amount: Double,
        val currency: String,
        val itemName: String,
        val last4: String,
        val receiptNumber: String,
        val timestamp: Long,
        val isRecurring: Boolean
    ) : StripeCheckoutState()
    data class Error(val message: String, val errorCode: String? = null) : StripeCheckoutState()
}

data class StripeTestPreset(
    val title: String,
    val description: String,
    val cardNumber: String,
    val expiry: String = "12/28",
    val cvc: String = "123",
    val postalCode: String = "75001",
    val willSucceed: Boolean = true
)

object StripePaymentService {
    // Stripe Configuration
    private const val STRIPE_PUBLISHABLE_KEY = "pk_live_spoton_demo_51NzkLoI3"
    private const val STRIPE_MERCHANT_NAME = "SpotOn Technologies Ltd."

    private val _checkoutState = MutableStateFlow<StripeCheckoutState>(StripeCheckoutState.Idle)
    val checkoutState: StateFlow<StripeCheckoutState> = _checkoutState.asStateFlow()

    private val _isTestMode = MutableStateFlow(true)
    val isTestMode: StateFlow<Boolean> = _isTestMode.asStateFlow()

    val testCardPresets = listOf(
        StripeTestPreset("Standard Visa (Instant Success)", "Standard 3DS-exempt charge", "4242 4242 4242 4242", "12/28", "424", "10001", true),
        StripeTestPreset("Mastercard Pro (Success)", "Instant Pro verification", "5555 5555 5555 4444", "11/29", "888", "90210", true),
        StripeTestPreset("Declined Card (Test Error)", "Simulates insufficient funds", "4000 0000 0000 0002", "08/27", "111", "10001", false),
        StripeTestPreset("3D Secure Challenge (Success)", "Simulates bank SMS OTP verification", "4000 0027 6000 3184", "04/28", "321", "75008", true)
    )

    fun toggleTestMode(enabled: Boolean) {
        _isTestMode.value = enabled
    }

    /**
     * Prepares a Stripe Checkout session for a subscription tier or lifetime purchase.
     */
    fun startTierCheckout(tier: SubscriptionTier) {
        val amount = when (tier) {
            SubscriptionTier.PREMIUM_MONTHLY -> MonetizationConfig.PRICE_PREMIUM_MONTHLY
            SubscriptionTier.PREMIUM_YEARLY -> MonetizationConfig.PRICE_PREMIUM_YEARLY
            SubscriptionTier.PREMIUM_LIFETIME -> MonetizationConfig.PRICE_LIFETIME
            SubscriptionTier.BUSINESS -> MonetizationConfig.PRICE_BUSINESS_MONTHLY
            SubscriptionTier.FREE -> 0.0
        }

        val isRecurring = tier != SubscriptionTier.PREMIUM_LIFETIME
        val title = when (tier) {
            SubscriptionTier.PREMIUM_MONTHLY -> "SpotOn Premium (Monthly)"
            SubscriptionTier.PREMIUM_YEARLY -> "SpotOn Premium (Annual Pass)"
            SubscriptionTier.PREMIUM_LIFETIME -> "SpotOn Premium (Lifetime License)"
            SubscriptionTier.BUSINESS -> "SpotOn Business Pro License"
            SubscriptionTier.FREE -> "SpotOn Free"
        }

        val piId = if (isRecurring) "sub_" + UUID.randomUUID().toString().take(18) else "pi_" + UUID.randomUUID().toString().take(18)
        val secret = "${piId}_secret_" + UUID.randomUUID().toString().take(12)

        _checkoutState.value = StripeCheckoutState.Ready(
            clientSecret = secret,
            paymentIntentId = piId,
            targetTitle = title,
            amount = amount,
            currency = "EUR",
            isSubscription = isRecurring,
            tier = tier,
            addon = null
        )
    }

    /**
     * Prepares a Stripe Checkout session for a single one-time Add-on pack.
     */
    fun startAddonCheckout(addon: AddonPack) {
        val piId = "pi_" + UUID.randomUUID().toString().take(18)
        val secret = "${piId}_secret_" + UUID.randomUUID().toString().take(12)

        _checkoutState.value = StripeCheckoutState.Ready(
            clientSecret = secret,
            paymentIntentId = piId,
            targetTitle = addon.title,
            amount = addon.price,
            currency = "EUR",
            isSubscription = false,
            tier = null,
            addon = addon
        )
    }

    /**
     * Processes payment confirmation via Stripe API / simulated gateway.
     */
    suspend fun confirmCardPayment(
        card: StripeCardInput,
        onSuccess: (tier: SubscriptionTier?, addon: AddonPack?) -> Unit
    ): Boolean {
        val currentState = _checkoutState.value
        if (currentState !is StripeCheckoutState.Ready) return false

        _checkoutState.value = StripeCheckoutState.Processing

        // Simulate network roundtrip to Stripe API
        delay(1400)

        // Check if test card was a failure card
        if (card.cleanNumber.endsWith("0002")) {
            _checkoutState.value = StripeCheckoutState.Error("Your card was declined: Insufficient funds (test decline).", "card_declined")
            return false
        }

        if (card.cleanNumber.length < 15 || !StripeCardInput.luhnCheck(card.cleanNumber)) {
            _checkoutState.value = StripeCheckoutState.Error("The card number is invalid.", "invalid_number")
            return false
        }

        val last4 = if (card.cleanNumber.length >= 4) card.cleanNumber.takeLast(4) else "4242"
        val receiptNum = "REC-" + (100000..999999).random()

        _checkoutState.value = StripeCheckoutState.Success(
            transactionId = currentState.paymentIntentId,
            amount = currentState.amount,
            currency = currentState.currency,
            itemName = currentState.targetTitle,
            last4 = last4,
            receiptNumber = receiptNum,
            timestamp = System.currentTimeMillis(),
            isRecurring = currentState.isSubscription
        )

        onSuccess(currentState.tier, currentState.addon)
        return true
    }

    /**
     * Processes 1-tap Google Pay / Express Stripe checkout.
     */
    suspend fun confirmGooglePay(
        onSuccess: (tier: SubscriptionTier?, addon: AddonPack?) -> Unit
    ): Boolean {
        val currentState = _checkoutState.value
        if (currentState !is StripeCheckoutState.Ready) return false

        _checkoutState.value = StripeCheckoutState.Processing
        delay(1100)

        val receiptNum = "GPAY-" + (100000..999999).random()

        _checkoutState.value = StripeCheckoutState.Success(
            transactionId = currentState.paymentIntentId,
            amount = currentState.amount,
            currency = currentState.currency,
            itemName = currentState.targetTitle,
            last4 = "Google Pay",
            receiptNumber = receiptNum,
            timestamp = System.currentTimeMillis(),
            isRecurring = currentState.isSubscription
        )

        onSuccess(currentState.tier, currentState.addon)
        return true
    }

    fun resetCheckout() {
        _checkoutState.value = StripeCheckoutState.Idle
    }

    fun formatCardNumberDisplay(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(16)
        return digits.chunked(4).joinToString(" ")
    }

    fun formatExpiryDisplay(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(4)
        return when {
            digits.length <= 2 -> digits
            else -> "${digits.substring(0, 2)}/${digits.substring(2)}"
        }
    }

    fun generateReceiptText(success: StripeCheckoutState.Success): String {
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(success.timestamp))
        val vat = success.amount * 0.20
        val subtotal = success.amount - vat
        return """
            ====================================================
                       STRIPE OFFICIAL PAYMENT RECEIPT          
            ====================================================
            Merchant:       $STRIPE_MERCHANT_NAME
            Transaction ID: ${success.transactionId}
            Receipt No:     #${success.receiptNumber}
            Date (UTC):     $dateStr
            Payment Method: Card ending in ${success.last4}
            Billing Type:   ${if (success.isRecurring) "Recurring Subscription" else "One-Time Payment"}
            ----------------------------------------------------
            ITEM                                      AMOUNT
            ${success.itemName.padEnd(38)} €${String.format(Locale.US, "%.2f", success.amount)}
            ----------------------------------------------------
            Subtotal (Net):                           €${String.format(Locale.US, "%.2f", subtotal)}
            VAT (20%):                                €${String.format(Locale.US, "%.2f", vat)}
            TOTAL PAID:                               €${String.format(Locale.US, "%.2f", success.amount)}
            ====================================================
            Status: PAID - Approved via Stripe Secure Gateway
            Thank you for supporting SpotOn!
        """.trimIndent()
    }
}
