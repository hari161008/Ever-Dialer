package com.coolappstore.everdialer.by.svhp.controller.sms

import com.coolappstore.everdialer.by.svhp.view.screen.OTP_REGEX

object SmsCategoryClassifier {

    private val TRANSACTION_REGEX = Regex(
        """\b(debited|credited|a/c|acct|account\s+(?:no|number|xx|\d)|txn|transaction|upi|imps|neft|rtgs|avl\s*bal|available\s+balance|card\s+ending|spent\s+on|payment\s+(?:of|received|successful|failed)|paid\s+(?:to|via)|invoice|receipt|bill\s+(?:amount|due|paid)|wallet\s+(?:credited|debited)|atm\s+withdrawal|bank\s+transfer)\b""",
        RegexOption.IGNORE_CASE
    )

    private val OFFERS_REGEX = Regex(
        """\b(offer|special\s+offer|discount|cashback|coupon|voucher|deal|flat\s+\d+%|up\s+to\s+\d+%|\d+%\s+off|save\s+(?:rs|inr|usd|\$|₹|€)\s*\d+|buy\s+1\s+get\s+1|bogo|free\s+gift)\b""",
        RegexOption.IGNORE_CASE
    )

    private val PROMOTIONS_REGEX = Regex(
        """\b(sale|mega\s+sale|flash\s+sale|promo|promotion|limited\s+time|shop\s+now|order\s+now|exclusive|new\s+arrival|launching|subscribe|unsubscribe|opt[- ]?out|membership|reward\s+points|earn\s+points)\b""",
        RegexOption.IGNORE_CASE
    )

    private val JOBS_REGEX = Regex(
        """\b(job|jobs|hiring|we\s+are\s+hiring|interview|vacancy|vacancies|career|resume|cv|recruiter|recruitment|salary|ctc|opening|openings|position|apply\s+now|shortlisted|walk[- ]?in|work\s+from\s+home)\b""",
        RegexOption.IGNORE_CASE
    )

    private val SCAM_REGEX = Regex(
        """\b(account\s+(?:suspended|blocked|frozen|deactivated)|kyc\s+(?:expired|pending|suspended|update\s+now)|update\s+your\s+kyc|urgent\s+action\s+required|verify\s+immediately|claim\s+your\s+prize|won\s+(?:a\s+)?(?:lottery|prize|jackpot)|lottery\s+winner|click\s+(?:here|link)\s+to\s+avoid|pan\s+card\s+blocked|sim\s+will\s+be\s+blocked)\b""",
        RegexOption.IGNORE_CASE
    )

    private val SPAM_REGEX = Regex(
        """\b(instant\s+loan|pre[- ]?approved\s+loan|personal\s+loan|betting|casino|rummy|fantasy\s+cricket|jackpot|crypto\s+giveaway|free\s+money|double\s+your\s+money|reply\s+stop\s+to\s+end|text\s+stop\s+to\s+unsubscribe)\b""",
        RegexOption.IGNORE_CASE
    )

    fun isOtp(snippet: String): Boolean = OTP_REGEX.containsMatchIn(snippet)
    fun isTransaction(snippet: String): Boolean = TRANSACTION_REGEX.containsMatchIn(snippet)
    fun isOffers(snippet: String): Boolean = OFFERS_REGEX.containsMatchIn(snippet)
    fun isPromotions(snippet: String): Boolean = PROMOTIONS_REGEX.containsMatchIn(snippet)
    fun isJobs(snippet: String): Boolean = JOBS_REGEX.containsMatchIn(snippet)
    fun isScam(snippet: String): Boolean = SCAM_REGEX.containsMatchIn(snippet)
    fun isSpam(snippet: String): Boolean = SPAM_REGEX.containsMatchIn(snippet)

    fun isPersonal(snippet: String, hasContactName: Boolean): Boolean {
        if (isOtp(snippet) || isTransaction(snippet) || isOffers(snippet) ||
            isPromotions(snippet) || isJobs(snippet) || isScam(snippet) || isSpam(snippet)
        ) {
            return false
        }
        return hasContactName || snippet.isNotBlank()
    }
}
