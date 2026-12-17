package com.coolappstore.everdialer.by.svhp.billing

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.coolappstore.everdialer.by.svhp.controller.util.AutoBackupManager
import com.coolappstore.everdialer.by.svhp.controller.util.ContactsHiderManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.modal.repository.ContactsRepository
import com.coolappstore.everdialer.by.svhp.view.screen.settings.KEY_SELECTED_APP_ICON
import com.coolappstore.everdialer.by.svhp.view.screen.settings.applyAppNamePreset
import com.coolappstore.everdialer.by.svhp.view.screen.settings.buildAppNamePresets
import com.coolappstore.everdialer.by.svhp.view.screen.settings.updateContactsLauncherAliasFull
import com.coolappstore.everdialer.by.svhp.view.screen.settings.updateSmsLauncherAlias
import com.coolappstore.everdialer.by.svhp.view.theme.AppFontConstants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext
import java.io.File
import java.util.concurrent.TimeUnit

data class MonthlyPlanTier(
    val basePlanId: String,
    val inrAmount: Int,
    val fallbackPrice: String
)

data class ForeverPlanTier(
    val productId: String,
    val inrAmount: Int,
    val fallbackPrice: String
)

data class ProStatusState(
    val isPurchasedPro: Boolean = false,
    val trialExpiryEpochMs: Long = 0L,
    val trialUsedTries: Int = 0,
    val activeTrialMinutes: Int = 60,
    val monthlyPrices: Map<String, String> = emptyMap(),
    val foreverPrices: Map<String, String> = emptyMap(),
    val billingConnected: Boolean = false,
    val statusMessage: String? = null,
    val unlockedProductId: String? = null,
    val unlockedBasePlanId: String? = null
) {
    fun isTrialActive(nowMs: Long = System.currentTimeMillis()): Boolean =
        trialExpiryEpochMs > nowMs

    fun isProUnlocked(nowMs: Long = System.currentTimeMillis()): Boolean =
        isPurchasedPro || isTrialActive(nowMs)

    val canStartTrial: Boolean
        get() = !isPurchasedPro

    val nextTrialMinutes: Int
        get() = when (trialUsedTries) {
            0 -> 60
            1 -> 30
            else -> 10
        }

    fun currentDisplayMinutes(nowMs: Long = System.currentTimeMillis()): Int =
        if (isTrialActive(nowMs)) activeTrialMinutes else nextTrialMinutes
}

/**
 * Play-store-only Pro entitlement, progressive free trial (1 hr -> 30 min -> 5 min),
 * automatic reset of locked features upon expiry, and Google Play Billing manager.
 */
object PlayProManager {
    private const val PREFS_NAME = "play_pro_prefs"
    private const val KEY_IS_PURCHASED_PRO = "is_purchased_pro"
    private const val KEY_TRIAL_EXPIRY_MS = "trial_expiry_epoch_ms"
    private const val KEY_TRIAL_USED_TRIES = "trial_used_tries"
    private const val KEY_TRIAL_ACTIVE_MINUTES = "trial_active_minutes"
    private const val KEY_UNLOCKED_PRODUCT_ID = "unlocked_product_id"
    private const val KEY_UNLOCKED_BASE_PLAN_ID = "unlocked_base_plan_id"
    private const val KEY_PENDING_PRODUCT_ID = "pending_purchase_product_id"
    private const val KEY_PENDING_BASE_PLAN_ID = "pending_purchase_base_plan_id"
    private const val TRIAL_WORK_NAME = "play_pro_trial_expiry"

    const val SUBS_PRODUCT_ID = "pro_monthly"

    val MONTHLY_TIERS = listOf(
        MonthlyPlanTier("monthly-35", 35, "₹35"),
        MonthlyPlanTier("monthly-45", 45, "₹45"),
        MonthlyPlanTier("monthly-55", 55, "₹55"),
        MonthlyPlanTier("monthly-65", 65, "₹65"),
        MonthlyPlanTier("monthly-75", 75, "₹75"),
        MonthlyPlanTier("monthly-100", 100, "₹100")
    )

    val FOREVER_TIERS = listOf(
        ForeverPlanTier("forever_900", 900, "₹900"),
        ForeverPlanTier("forever_1200", 1200, "₹1,200"),
        ForeverPlanTier("forever_2400", 2400, "₹2,400"),
        ForeverPlanTier("forever_4000", 4000, "₹4,000"),
        ForeverPlanTier("forever_5500", 5500, "₹5,500"),
        ForeverPlanTier("forever_7500", 7500, "₹7,500"),
        ForeverPlanTier("forever_8800", 8800, "₹8,800"),
        ForeverPlanTier("forever_10000", 10000, "₹10,000")
    )

    /**
     * Approximate INR-per-1-unit rates for worldwide ISO-4217 currencies used as a local
     * region fallback before Google Play Billing returns live localized `formattedPrice`.
     */
    private val inrPerCurrencyUnit: Map<String, Double> = mapOf(
        "INR" to 1.0,
        // Americas
        "USD" to 85.0, "CAD" to 61.0, "MXN" to 4.2, "BRL" to 15.0, "ARS" to 0.085,
        "CLP" to 0.087, "COP" to 0.0195, "PEN" to 22.6, "UYU" to 2.0, "BOB" to 12.3,
        "PYG" to 0.011, "CRC" to 0.167, "GTQ" to 11.0, "HNL" to 3.38, "NIO" to 2.31,
        "DOP" to 1.41, "JMD" to 0.54, "TTD" to 12.5, "PAB" to 85.0,
        "BMD" to 85.0, "KYD" to 102.0, "BSD" to 85.0, "BBD" to 42.5, "AWG" to 47.5, "ANG" to 47.5,
        // Europe
        "EUR" to 92.0, "GBP" to 108.0, "CHF" to 97.0, "SEK" to 7.8, "NOK" to 7.7,
        "DKK" to 12.3, "ISK" to 0.61, "PLN" to 21.3, "CZK" to 3.6, "HUF" to 0.22,
        "RON" to 18.5, "BGN" to 47.0, "RSD" to 0.78, "BAM" to 47.0, "ALL" to 0.91,
        "MKD" to 1.49, "MDL" to 4.65, "UAH" to 2.05, "BYN" to 26.0, "RUB" to 0.88,
        "TRY" to 2.45, "GEL" to 30.8, "AMD" to 0.22, "AZN" to 50.0,
        // Middle East & Africa
        "AED" to 23.1, "SAR" to 22.6, "QAR" to 23.3, "KWD" to 276.0, "BHD" to 225.0,
        "OMR" to 221.0, "JOD" to 120.0, "ILS" to 23.5, "EGP" to 1.71, "MAD" to 8.5,
        "DZD" to 0.63, "TND" to 27.0, "IQD" to 0.065, "LBP" to 0.00095,
        "ZAR" to 4.7, "NGN" to 0.052, "KES" to 0.66, "GHS" to 5.4, "ETB" to 0.68,
        "TZS" to 0.032, "UGX" to 0.023, "RWF" to 0.062, "XOF" to 0.14, "XAF" to 0.14,
        "MUR" to 1.83, "BWP" to 6.2, "NAD" to 4.7, "ZMW" to 3.1, "AOA" to 0.093,
        // Asia & Oceania
        "JPY" to 0.56, "CNY" to 11.7, "HKD" to 10.9, "MOP" to 10.6, "TWD" to 2.62, "KRW" to 0.061,
        "SGD" to 63.0, "MYR" to 19.0, "THB" to 2.45, "IDR" to 0.0053, "PHP" to 1.45,
        "VND" to 0.0033, "KHR" to 0.021, "LAK" to 0.0039, "MMK" to 0.040, "BND" to 63.0,
        "PKR" to 0.30, "BDT" to 0.71, "LKR" to 0.29, "NPR" to 0.625, "BTN" to 1.0,
        "MVR" to 5.5, "AFN" to 1.21, "KZT" to 0.17, "UZS" to 0.0066, "KGS" to 0.98,
        "TJS" to 7.8, "MNT" to 0.025,
        "AUD" to 55.0, "NZD" to 50.0, "FJD" to 37.5, "PGK" to 21.3
    )

    private fun resolveSystemRegionLocale(context: Context?): java.util.Locale {
        val sysLocales = android.content.res.Resources.getSystem().configuration.locales
        for (i in 0 until sysLocales.size()) {
            val loc = sysLocales.get(i)
            if (!loc.country.isNullOrBlank()) return loc
        }
        if (context != null) {
            val ctxLocales = context.resources.configuration.locales
            for (i in 0 until ctxLocales.size()) {
                val loc = ctxLocales.get(i)
                if (!loc.country.isNullOrBlank()) return loc
            }
            try {
                val tm = context.getSystemService(android.telephony.TelephonyManager::class.java)
                val iso = tm?.networkCountryIso?.takeIf { it.length == 2 }
                    ?: tm?.simCountryIso?.takeIf { it.length == 2 }
                if (!iso.isNullOrBlank()) {
                    return java.util.Locale.Builder().setLanguage("en").setRegion(iso.uppercase()).build()
                }
            } catch (_: Throwable) {}
        }
        val def = java.util.Locale.getDefault()
        if (!def.country.isNullOrBlank()) return def
        return java.util.Locale.forLanguageTag("en-IN")
    }

    /**
     * Balanced commercial regional pricing multipliers relative to India (`1.0x`),
     * capped at `4.0x` for high-conversion utility pricing while keeping Tier-4 & India at `1.0x`.
     */
    private val countryMultipliers: Map<String, Double> = mapOf(
        // Base reference
        "IN" to 1.0,
        // Tier 1 — Ultra-high-cost markets (4.0x max)
        "CH" to 4.0, "LI" to 4.0, "LU" to 4.0, "NO" to 4.0, "DK" to 4.0, "IS" to 4.0,
        "QA" to 4.0, "KW" to 4.0, "MC" to 4.0, "FO" to 4.0, "BM" to 4.0, "KY" to 4.0,
        // Tier 1B — USA (3.5x)
        "US" to 3.5,
        // Tier 2 — Major developed markets (3.0x)
        "DE" to 3.0, "FR" to 3.0, "GB" to 3.0, "IE" to 3.0, "NL" to 3.0, "BE" to 3.0,
        "AT" to 3.0, "FI" to 3.0, "SE" to 3.0, "CA" to 3.0, "AU" to 3.0, "NZ" to 3.0,
        "AE" to 3.0, "JP" to 3.0, "IL" to 3.0, "HK" to 3.0, "MO" to 3.0,
        "AD" to 3.0, "SM" to 3.0, "VA" to 3.0, "GI" to 3.0, "IM" to 3.0, "JE" to 3.0, "GG" to 3.0, "GL" to 3.0,
        // Tier 2B — High-mid developed & Gulf peers (2.5x)
        "SG" to 2.5, "KR" to 2.5, "ES" to 2.5, "IT" to 2.5, "SA" to 2.5, "BH" to 2.5, "OM" to 2.5,
        "TW" to 2.5, "BN" to 2.5, "MT" to 2.5, "CY" to 2.5, "SI" to 2.5, "EE" to 2.5, "CZ" to 2.5,
        "PR" to 2.5, "BS" to 2.5, "VI" to 2.5, "GU" to 2.5, "AW" to 2.5,
        // Tier 3 — Upper-mid Europe, LatAm & Caribbean (2.0x)
        "PT" to 2.0, "GR" to 2.0, "PL" to 2.0, "HU" to 2.0, "SK" to 2.0, "LV" to 2.0, "LT" to 2.0,
        "HR" to 2.0, "CL" to 2.0, "UY" to 2.0, "PA" to 2.0, "CR" to 2.0, "BB" to 2.0, "CW" to 2.0, "TT" to 2.0,
        // Tier 3B — Price-sensitive upper-mid emerging markets (1.5x)
        "RO" to 1.5, "BG" to 1.5, "MY" to 1.5, "TH" to 1.5, "MX" to 1.5, "BR" to 1.5, "CN" to 1.5
        // All Tier 4 / low-tier countries default to 1.0x
    )

    private fun resolveMultiplier(regionLocale: java.util.Locale): Double {
        val country = regionLocale.country.uppercase()
        return countryMultipliers[country] ?: 1.0
    }

    /**
     * Formats a fallback display price in the user's system region currency when live
     * Play Billing ProductDetails haven't loaded yet. Applies the regional coffee-index
     * multiplier (keeping India & Tier-4 at 1.0x). Once Play Store returns live
     * ProductDetails, Play Billing's localized `formattedPrice` always takes precedence.
     */
    fun formatFallbackPrice(inrAmount: Int, context: Context? = appContext): String {
        val regionLocale = resolveSystemRegionLocale(context)
        val currency = runCatching { java.util.Currency.getInstance(regionLocale) }.getOrNull()
        val code = currency?.currencyCode ?: "INR"

        if (code == "INR") {
            val nf = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.forLanguageTag("en-IN"))
            nf.maximumFractionDigits = 0
            return nf.format(inrAmount)
        }

        val effectiveInr = inrAmount * resolveMultiplier(regionLocale)
        val rate = inrPerCurrencyUnit[code]
        if (rate != null && currency != null) {
            val converted = effectiveInr / rate
            val nf = java.text.NumberFormat.getCurrencyInstance(regionLocale)
            nf.currency = currency
            if (currency.defaultFractionDigits == 0) {
                nf.maximumFractionDigits = 0
                return nf.format(kotlin.math.round(converted).coerceAtLeast(1.0))
            }
            nf.maximumFractionDigits = 2
            val rounded = kotlin.math.round(converted * 100.0) / 100.0
            return nf.format(rounded.coerceAtLeast(0.01))
        }

        // Universal fallback for any rare territory not in the table: show USD in that locale
        val usd = java.util.Currency.getInstance("USD")
        val nf = java.text.NumberFormat.getCurrencyInstance(regionLocale)
        nf.currency = usd
        nf.maximumFractionDigits = 2
        val convertedUsd = kotlin.math.round((effectiveInr / 85.0) * 100.0) / 100.0
        return nf.format(convertedUsd.coerceAtLeast(0.01))
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(ProStatusState())
    val state: StateFlow<ProStatusState> = _state.asStateFlow()

    private val _isUnlocked = MutableStateFlow(false)
    private val _isPurchasedPro = MutableStateFlow(false)

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var billingClient: BillingClient? = null

    @Volatile
    private var subsProductDetails: ProductDetails? = null

    @Volatile
    private var foreverProductDetails: Map<String, ProductDetails> = emptyMap()

    @Volatile
    private var isConnecting = false

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun resolveAppPrefs(context: Context): PreferenceManager =
        try {
            GlobalContext.getOrNull()?.get<PreferenceManager>()
        } catch (_: Throwable) {
            null
        } ?: PreferenceManager(context.applicationContext)

    fun init(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        syncFromPrefs(ctx, resetIfLocked = true)
        ensureBillingClient(ctx)
        connectAndQuery(ctx)
    }

    fun observeProUnlocked(context: Context): StateFlow<Boolean> {
        syncFromPrefs(context.applicationContext, resetIfLocked = false)
        return _isUnlocked.asStateFlow()
    }

    fun observePurchasedPro(context: Context): StateFlow<Boolean> {
        syncFromPrefs(context.applicationContext, resetIfLocked = false)
        return _isPurchasedPro.asStateFlow()
    }

    fun isProUnlocked(context: Context): Boolean {
        syncFromPrefs(context.applicationContext, resetIfLocked = true)
        return _isUnlocked.value
    }

    fun refreshState(context: Context) {
        val ctx = context.applicationContext
        syncFromPrefs(ctx, resetIfLocked = true)
        if (billingClient?.isReady == true) {
            queryActivePurchases(ctx)
        } else {
            connectAndQuery(ctx)
        }
    }

    fun setTrialEnabled(context: Context, enabled: Boolean) {
        val ctx = context.applicationContext
        val p = prefs(ctx)
        val wm = WorkManager.getInstance(ctx)

        if (enabled) {
            val used = p.getInt(KEY_TRIAL_USED_TRIES, 0)
            val durationMin = when (used) {
                0 -> 60
                1 -> 30
                else -> 10
            }
            val durationMs = durationMin * 60L * 1000L
            val expiry = System.currentTimeMillis() + durationMs

            p.edit()
                .putLong(KEY_TRIAL_EXPIRY_MS, expiry)
                .putInt(KEY_TRIAL_USED_TRIES, (used + 1).coerceAtMost(2))
                .putInt(KEY_TRIAL_ACTIVE_MINUTES, durationMin)
                .apply()

            val request = OneTimeWorkRequestBuilder<PlayTrialExpiryWorker>()
                .setInitialDelay(durationMs, TimeUnit.MILLISECONDS)
                .build()
            wm.enqueueUniqueWork(TRIAL_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
            syncFromPrefs(ctx, resetIfLocked = false)
        } else {
            p.edit().putLong(KEY_TRIAL_EXPIRY_MS, 0L).apply()
            wm.cancelUniqueWork(TRIAL_WORK_NAME)
            syncFromPrefs(ctx, resetIfLocked = true)
        }
    }

    fun clearStatusMessage() {
        _state.value = _state.value.copy(statusMessage = null)
    }

    fun launchMonthlyPurchase(activity: Activity, basePlanId: String) {
        val ctx = activity.applicationContext
        val details = subsProductDetails
        val offer = details?.subscriptionOfferDetails?.firstOrNull { it.basePlanId == basePlanId }
        if (details == null || offer == null) {
            connectAndQuery(ctx)
            _state.value = _state.value.copy(
                statusMessage = "Product \"$SUBS_PRODUCT_ID ($basePlanId)\" is not active in Google Play Console yet."
            )
            return
        }
        val client = ensureBillingClient(ctx)
        if (!client.isReady) {
            connectAndQuery(ctx)
            _state.value = _state.value.copy(
                statusMessage = "Connecting to Google Play Store. Please try again."
            )
            return
        }
        prefs(ctx).edit()
            .putString(KEY_PENDING_PRODUCT_ID, SUBS_PRODUCT_ID)
            .putString(KEY_PENDING_BASE_PLAN_ID, basePlanId)
            .apply()
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offer.offerToken)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        client.launchBillingFlow(activity, flowParams)
    }

    fun launchForeverPurchase(activity: Activity, productId: String) {
        val ctx = activity.applicationContext
        val details = foreverProductDetails[productId]
        if (details == null) {
            connectAndQuery(ctx)
            _state.value = _state.value.copy(
                statusMessage = "Product \"$productId\" is not active in Google Play Console yet."
            )
            return
        }
        val client = ensureBillingClient(ctx)
        if (!client.isReady) {
            connectAndQuery(ctx)
            _state.value = _state.value.copy(
                statusMessage = "Connecting to Google Play Store. Please try again."
            )
            return
        }
        prefs(ctx).edit()
            .putString(KEY_PENDING_PRODUCT_ID, productId)
            .remove(KEY_PENDING_BASE_PLAN_ID)
            .apply()
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        client.launchBillingFlow(activity, flowParams)
    }

    fun restorePurchases(context: Context) {
        val ctx = context.applicationContext
        if (billingClient?.isReady == true) {
            queryActivePurchases(ctx)
        } else {
            connectAndQuery(ctx)
        }
    }

    private fun syncFromPrefs(context: Context, resetIfLocked: Boolean) {
        val p = prefs(context)
        val purchased = p.getBoolean(KEY_IS_PURCHASED_PRO, false)
        var expiry = p.getLong(KEY_TRIAL_EXPIRY_MS, 0L)
        val usedTries = p.getInt(KEY_TRIAL_USED_TRIES, 0)
        val activeMinutes = p.getInt(KEY_TRIAL_ACTIVE_MINUTES, 60)
        val unlockedProduct = if (purchased) p.getString(KEY_UNLOCKED_PRODUCT_ID, null)?.takeIf { it.isNotBlank() } else null
        val unlockedBasePlan = if (purchased) p.getString(KEY_UNLOCKED_BASE_PLAN_ID, null)?.takeIf { it.isNotBlank() } else null
        val now = System.currentTimeMillis()
        var justExpired = false
        if (expiry in 1L..now) {
            expiry = 0L
            p.edit().putLong(KEY_TRIAL_EXPIRY_MS, 0L).apply()
            justExpired = true
        }
        val updated = _state.value.copy(
            isPurchasedPro = purchased,
            trialExpiryEpochMs = expiry,
            trialUsedTries = usedTries,
            activeTrialMinutes = activeMinutes,
            unlockedProductId = unlockedProduct,
            unlockedBasePlanId = unlockedBasePlan
        )
        _state.value = updated
        _isPurchasedPro.value = purchased
        val unlockedNow = updated.isProUnlocked(now)
        _isUnlocked.value = unlockedNow

        if (!unlockedNow && (justExpired || resetIfLocked)) {
            resetLockedFeaturesToDefaults(context)
        }
    }

    /**
     * Resets every locked Play-only Pro feature back to its default configuration
     * whenever the user's free trial expires (or is turned off) without an active purchase.
     */
    fun resetLockedFeaturesToDefaults(context: Context) {
        val ctx = context.applicationContext
        val appPrefs = resolveAppPrefs(ctx)

        // 1. Liquid & Blur Effects
        if (appPrefs.getBoolean(PreferenceManager.KEY_LIQUID_GLASS, false)) {
            appPrefs.setBoolean(PreferenceManager.KEY_LIQUID_GLASS, false)
        }
        if (appPrefs.getBoolean(PreferenceManager.KEY_BLUR_EFFECTS, false)) {
            appPrefs.setBoolean(PreferenceManager.KEY_BLUR_EFFECTS, false)
        }

        // 2. Saturated Colors
        if (appPrefs.getBoolean(PreferenceManager.KEY_SATURATED_COLORS, false)) {
            appPrefs.setBoolean(PreferenceManager.KEY_SATURATED_COLORS, false)
            appPrefs.setString(PreferenceManager.KEY_SOLID_ICONS_DARK, PreferenceManager.SOLID_ICONS_STYLE_DIM)
            appPrefs.setString(PreferenceManager.KEY_SOLID_ICONS_LIGHT, PreferenceManager.SOLID_ICONS_STYLE_DIM)
            appPrefs.setSaturatedTarget(PreferenceManager.SATURATED_TARGET_CONTAINER)
            appPrefs.setString(PreferenceManager.KEY_SATURATED_MODES, PreferenceManager.DEFAULT_SATURATED_MODES)
        }

        // 3. External .ttf font
        try {
            val customFontFile = File(ctx.filesDir, "custom_font.ttf")
            if (customFontFile.exists()) customFontFile.delete()
        } catch (_: Throwable) {}
        val savedFont = appPrefs.getString(PreferenceManager.KEY_CUSTOM_FONT_PATH, AppFontConstants.FONT_ID_SYSTEM)
        if (!savedFont.isNullOrEmpty() && (savedFont.startsWith("/") || savedFont.contains("custom_font.ttf"))) {
            appPrefs.setString(PreferenceManager.KEY_CUSTOM_FONT_PATH, AppFontConstants.FONT_ID_SYSTEM)
        }

        // 4. Text Animations
        if (appPrefs.getBoolean(PreferenceManager.KEY_TEXT_ANIM_ENABLED, false)) {
            appPrefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_ENABLED, false)
        }

        // 5. Show Back button and settings heading at bottom
        if (appPrefs.getBoolean(PreferenceManager.KEY_SETTINGS_HEADER_AT_BOTTOM, false)) {
            appPrefs.setBoolean(PreferenceManager.KEY_SETTINGS_HEADER_AT_BOTTOM, false)
        }

        // 6. Custom App Names (Dialer, Contacts, SMS)
        if ((appPrefs.getString(PreferenceManager.KEY_APP_NAME_PRESET, "default") ?: "default") != "default") {
            appPrefs.setString(PreferenceManager.KEY_APP_NAME_PRESET, "default")
            try {
                val defEntry = buildAppNamePresets(ctx).firstOrNull { it.key == "default" }
                if (defEntry != null) applyAppNamePreset(ctx, appPrefs, defEntry)
            } catch (_: Throwable) {}
        }
        if ((appPrefs.getString(PreferenceManager.KEY_CONTACTS_LAUNCHER_APP_NAME, "Ever Contacts") ?: "Ever Contacts") != "Ever Contacts") {
            appPrefs.setString(PreferenceManager.KEY_CONTACTS_LAUNCHER_APP_NAME, "Ever Contacts")
            try {
                val enabled = appPrefs.getBoolean(PreferenceManager.KEY_CONTACTS_LAUNCHER_ICON_ENABLED, true)
                val icon = appPrefs.getString(PreferenceManager.KEY_CONTACTS_SELECTED_APP_ICON, "default") ?: "default"
                updateContactsLauncherAliasFull(ctx, enabled, "Ever Contacts", icon)
            } catch (_: Throwable) {}
        }
        if ((appPrefs.getString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, "Ever SMS") ?: "Ever SMS") != "Ever SMS") {
            appPrefs.setString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, "Ever SMS")
            try {
                val enabled = appPrefs.getBoolean(PreferenceManager.KEY_SMS_LAUNCHER_ICON_ENABLED, true)
                val icon = appPrefs.getString(PreferenceManager.KEY_SMS_SELECTED_APP_ICON, "default") ?: "default"
                updateSmsLauncherAlias(ctx, enabled, "Ever SMS", icon)
            } catch (_: Throwable) {}
        }

        // 7. Motion Blur in Animation
        if (appPrefs.getBoolean(PreferenceManager.KEY_MOTION_BLUR_ANIMATION, false)) {
            appPrefs.setBoolean(PreferenceManager.KEY_MOTION_BLUR_ANIMATION, false)
        }

        // 8. Dialpad Button Style -> Custom
        if (appPrefs.getDialpadButtonStyle() == PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM) {
            appPrefs.setDialpadButtonStyle(PreferenceManager.DIALPAD_BUTTON_STYLE_SQUIRCLE)
            appPrefs.setDialpadCustomShape("default")
            appPrefs.setDialpadCustomShapeAnimate(false)
            appPrefs.setDialpadCustomLetterSize(PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT)
            appPrefs.setDialpadCustomBgShapeSize(PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT)
        }

        // 9. Custom Header (Contact Info Header BG)
        if ((appPrefs.getString(PreferenceManager.KEY_CONTACT_HEADER_BG_TYPE, "none") ?: "none") != "none") {
            appPrefs.setString(PreferenceManager.KEY_CONTACT_HEADER_BG_TYPE, "none")
            appPrefs.setString(PreferenceManager.KEY_CONTACT_HEADER_BG_PATH, "")
            appPrefs.setFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_ZOOM, 1f)
            appPrefs.setFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_PAN_X, 0f)
            appPrefs.setFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_PAN_Y, 0f)
            appPrefs.setFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_DIM, 0f)
            appPrefs.setFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_BLUR, 0f)
            appPrefs.setFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_VIDEO_SPEED, 1.0f)
        }

        // 10. Ring Haptics -> Auto
        if (appPrefs.getBoolean(PreferenceManager.KEY_RING_HAPTIC_AUTO, false)) {
            appPrefs.setBoolean(PreferenceManager.KEY_RING_HAPTIC_AUTO, false)
        }

        // 11. Authentication -> Pattern & Password
        val hasPattern = !(appPrefs.getString(PreferenceManager.KEY_BIOMETRICS_PATTERN, "") ?: "").isEmpty()
        val hasPassword = !(appPrefs.getString(PreferenceManager.KEY_BIOMETRICS_PASSWORD, "") ?: "").isEmpty()
        if (hasPattern) appPrefs.setString(PreferenceManager.KEY_BIOMETRICS_PATTERN, "")
        if (hasPassword) appPrefs.setString(PreferenceManager.KEY_BIOMETRICS_PASSWORD, "")

        val authType = appPrefs.getString(PreferenceManager.KEY_BIOMETRICS_TYPE, "") ?: ""
        if (authType == "pattern" || authType == "password") {
            appPrefs.setString(PreferenceManager.KEY_BIOMETRICS_TYPE, "")
            appPrefs.setBoolean(PreferenceManager.KEY_BIOMETRICS_APP_LOCK, false)
            appPrefs.setBoolean(PreferenceManager.KEY_BIOMETRICS_CALL_LOCK, false)
            appPrefs.setLockOutgoingCalls(false)
            appPrefs.setLockUssdTrigger(false)
            appPrefs.setAutoVerify(false)
        }
        val backupType = appPrefs.getBiometricsBackupType()
        if (backupType == "pattern" || backupType == "password") {
            appPrefs.setString(PreferenceManager.KEY_BIOMETRICS_BACKUP_TYPE, "")
        }

        // 12. Auto Speaker
        if (appPrefs.getBoolean(PreferenceManager.KEY_AUTO_SPEAKER, false)) {
            appPrefs.setBoolean(PreferenceManager.KEY_AUTO_SPEAKER, false)
        }

        // 13. Confirm Placing a Call
        if (appPrefs.getBoolean(PreferenceManager.KEY_CONFIRM_PLACING_CALL, false)) {
            appPrefs.setBoolean(PreferenceManager.KEY_CONFIRM_PLACING_CALL, false)
        }

        // 14. Contacts Hider (restore any hidden-from-phonebook contacts first, then reset all prefs)
        val hasContactsHiderConfig =
            !(appPrefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_CODE, "") ?: "").isEmpty() ||
                !(appPrefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_IDS, "") ?: "").isEmpty() ||
                appPrefs.getBoolean(PreferenceManager.KEY_CONTACTS_HIDER_HIDE_NAMES, false) ||
                appPrefs.getBoolean(PreferenceManager.KEY_CONTACTS_HIDER_HIDE_MENU, false) ||
                appPrefs.getBoolean(PreferenceManager.KEY_CONTACTS_HIDER_HIDE_EVERYWHERE, false) ||
                appPrefs.getBoolean(PreferenceManager.KEY_CONTACTS_HIDER_HIDE_IN_CONTACTS, false) ||
                ContactsHiderManager.getBackedUpContacts(appPrefs).isNotEmpty()
        if (hasContactsHiderConfig) {
            val backedUpIds = ContactsHiderManager.getBackedUpContacts(appPrefs).keys.toList()
            if (backedUpIds.isNotEmpty()) {
                scope.launch {
                    try {
                        val repo = ContactsRepository(ctx.contentResolver, ctx)
                        backedUpIds.forEach { id ->
                            try {
                                ContactsHiderManager.restoreToPhonebook(ctx, appPrefs, repo, id)
                            } catch (_: Throwable) {}
                        }
                    } catch (_: Throwable) {}
                }
            }
            appPrefs.setString(PreferenceManager.KEY_CONTACTS_HIDER_CODE, "")
            appPrefs.setString(PreferenceManager.KEY_CONTACTS_HIDER_IDS, "")
            appPrefs.setBoolean(PreferenceManager.KEY_CONTACTS_HIDER_HIDE_NAMES, false)
            appPrefs.setBoolean(PreferenceManager.KEY_CONTACTS_HIDER_HIDE_MENU, false)
            appPrefs.setBoolean(PreferenceManager.KEY_CONTACTS_HIDER_HIDE_EVERYWHERE, false)
            appPrefs.setBoolean(PreferenceManager.KEY_CONTACTS_HIDER_HIDE_IN_CONTACTS, false)
        }

        // 15. Auto Backup
        if (appPrefs.isAutoBackupEnabled()) {
            appPrefs.setAutoBackupEnabled(false)
            try {
                AutoBackupManager.cancelAutoBackup(ctx)
            } catch (_: Throwable) {}
        }
    }

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->
        val ctx = appContext ?: return@PurchasesUpdatedListener
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    handlePurchases(ctx, purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> Unit
            else -> {
                _state.value = _state.value.copy(
                    statusMessage = result.debugMessage.takeIf { it.isNotBlank() }
                        ?: "Purchase could not be completed."
                )
            }
        }
    }

    private fun ensureBillingClient(context: Context): BillingClient {
        billingClient?.let { return it }
        synchronized(this) {
            billingClient?.let { return it }
            val pendingParams = PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
            val client = BillingClient.newBuilder(context.applicationContext)
                .setListener(purchasesUpdatedListener)
                .enableAutoServiceReconnection()
                .enablePendingPurchases(pendingParams)
                .build()
            billingClient = client
            return client
        }
    }

    private fun connectAndQuery(context: Context) {
        val ctx = context.applicationContext
        val client = ensureBillingClient(ctx)
        if (client.isReady) {
            queryProductDetails(client)
            queryActivePurchases(ctx)
            return
        }
        if (isConnecting) return
        isConnecting = true
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                isConnecting = false
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    _state.value = _state.value.copy(billingConnected = true)
                    queryProductDetails(client)
                    queryActivePurchases(ctx)
                } else {
                    _state.value = _state.value.copy(billingConnected = false)
                }
            }

            override fun onBillingServiceDisconnected() {
                isConnecting = false
                _state.value = _state.value.copy(billingConnected = false)
            }
        })
    }

    private fun queryProductDetails(client: BillingClient) {
        val subsProduct = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(SUBS_PRODUCT_ID)
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(subsProduct))
            .build()
        client.queryProductDetailsAsync(subsParams) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = queryResult.productDetailsList
                val details = list.firstOrNull { it.productId == SUBS_PRODUCT_ID }
                subsProductDetails = details
                val priceMap = buildMap {
                    details?.subscriptionOfferDetails?.forEach { offer ->
                        val formatted = offer.pricingPhases.pricingPhaseList.firstOrNull()?.formattedPrice
                        if (!formatted.isNullOrBlank()) {
                            put(offer.basePlanId, formatted)
                        }
                    }
                }
                _state.value = _state.value.copy(monthlyPrices = priceMap)
            }
        }

        val inappProducts = FOREVER_TIERS.map { tier ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(tier.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val inappParams = QueryProductDetailsParams.newBuilder()
            .setProductList(inappProducts)
            .build()
        client.queryProductDetailsAsync(inappParams) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = queryResult.productDetailsList
                val map = list.associateBy { it.productId }
                foreverProductDetails = map
                val priceMap = map.mapValues { (_, details) ->
                    details.oneTimePurchaseOfferDetails?.formattedPrice ?: ""
                }.filterValues { it.isNotBlank() }
                _state.value = _state.value.copy(foreverPrices = priceMap)
            }
        }
    }

    private fun queryActivePurchases(context: Context) {
        val client = billingClient ?: return
        if (!client.isReady) return

        var subsActive = false
        var inappActive = false
        var activeSubsList: List<Purchase> = emptyList()
        var activeInappList: List<Purchase> = emptyList()
        var completedCalls = 0

        fun onQueryFinished(purchases: List<Purchase>, isSubs: Boolean) {
            val active = purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
            acknowledgeIfNeeded(client, active)
            if (isSubs) {
                subsActive = active.isNotEmpty()
                activeSubsList = active
            } else {
                inappActive = active.isNotEmpty()
                activeInappList = active
            }
            completedCalls++
            if (completedCalls >= 2) {
                val isPro = subsActive || inappActive
                val editor = prefs(context).edit().putBoolean(KEY_IS_PURCHASED_PRO, isPro)
                if (isPro) {
                    applyUnlockedPlanToPrefs(context, editor, activeInappList + activeSubsList, fromNewPurchase = false)
                } else {
                    editor.remove(KEY_UNLOCKED_PRODUCT_ID).remove(KEY_UNLOCKED_BASE_PLAN_ID)
                }
                editor.apply()
                syncFromPrefs(context, resetIfLocked = !isPro)
            }
        }

        client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                onQueryFinished(purchases, isSubs = true)
            } else {
                completedCalls++
            }
        }

        client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                onQueryFinished(purchases, isSubs = false)
            } else {
                completedCalls++
            }
        }
    }

    private fun handlePurchases(context: Context, purchases: List<Purchase>) {
        val client = billingClient ?: return
        val purchased = purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        acknowledgeIfNeeded(client, purchased)
        if (purchased.isNotEmpty()) {
            val editor = prefs(context).edit().putBoolean(KEY_IS_PURCHASED_PRO, true)
            applyUnlockedPlanToPrefs(context, editor, purchased, fromNewPurchase = true)
            editor.apply()
            syncFromPrefs(context, resetIfLocked = false)
        }
    }

    private fun applyUnlockedPlanToPrefs(
        context: Context,
        editor: SharedPreferences.Editor,
        purchases: List<Purchase>,
        fromNewPurchase: Boolean
    ) {
        val p = prefs(context)
        val allProductIds = purchases.flatMap { it.products }
        val foreverProductId = FOREVER_TIERS.firstOrNull { tier -> tier.productId in allProductIds }?.productId
        if (foreverProductId != null) {
            editor.putString(KEY_UNLOCKED_PRODUCT_ID, foreverProductId)
            editor.remove(KEY_UNLOCKED_BASE_PLAN_ID)
            return
        }
        if (SUBS_PRODUCT_ID in allProductIds) {
            editor.putString(KEY_UNLOCKED_PRODUCT_ID, SUBS_PRODUCT_ID)
            val pendingProduct = p.getString(KEY_PENDING_PRODUCT_ID, null)
            val pendingBasePlan = p.getString(KEY_PENDING_BASE_PLAN_ID, null)
            val existingBasePlan = p.getString(KEY_UNLOCKED_BASE_PLAN_ID, null)
            val resolvedBasePlan = when {
                fromNewPurchase && pendingProduct == SUBS_PRODUCT_ID && !pendingBasePlan.isNullOrBlank() -> pendingBasePlan
                !existingBasePlan.isNullOrBlank() -> existingBasePlan
                pendingProduct == SUBS_PRODUCT_ID && !pendingBasePlan.isNullOrBlank() -> pendingBasePlan
                else -> null
            }
            if (resolvedBasePlan != null) {
                editor.putString(KEY_UNLOCKED_BASE_PLAN_ID, resolvedBasePlan)
            }
        }
    }

    private fun acknowledgeIfNeeded(client: BillingClient, purchases: List<Purchase>) {
        purchases.forEach { purchase ->
            if (!purchase.isAcknowledged) {
                val params = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                client.acknowledgePurchase(params) { _ -> }
            }
        }
    }

    fun formatRemainingTime(expiryMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        val diffSeconds = ((expiryMs - nowMs).coerceAtLeast(0L) / 1000L).toInt()
        val mins = diffSeconds / 60
        val secs = diffSeconds % 60
        return String.format("%02d:%02d", mins, secs)
    }
}

class PlayTrialExpiryWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        PlayProManager.refreshState(applicationContext)
        return Result.success()
    }
}
