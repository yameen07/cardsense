package com.cardsense.smsparser.config

data class ExclusionRule(
    val reason: String,
    val patterns: List<Regex>,
    val confidence: Double = 0.95
)

object ExclusionRules {
    val rules: List<ExclusionRule> = listOf(
        ExclusionRule(
            reason = "OTP",
            patterns = listOf(
                Regex("\\bOTP\\b", RegexOption.IGNORE_CASE),
                Regex("one[\\s-]?time\\s+password", RegexOption.IGNORE_CASE),
                Regex("verification\\s+code", RegexOption.IGNORE_CASE),
                Regex("\\b\\d{4,8}\\b.*valid\\s+for", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.98
        ),
        ExclusionRule(
            reason = "DEBIT_CARD",
            patterns = listOf(
                Regex("Debit\\s+Card", RegexOption.IGNORE_CASE),
                Regex("\\bDC\\b.*\\bending\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.95
        ),
        ExclusionRule(
            reason = "UPI_BANK_ACCOUNT",
            patterns = listOf(
                Regex("\\bvia\\s+UPI\\b", RegexOption.IGNORE_CASE),
                Regex("\\bUPI/", RegexOption.IGNORE_CASE),
                Regex("UPI\\s+Ref", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.95
        ),
        ExclusionRule(
            reason = "SAVINGS_ACCOUNT",
            patterns = listOf(
                Regex("\\bSALARY\\b", RegexOption.IGNORE_CASE),
                Regex("\\bcredited\\s+to\\s+your\\s+A/?c\\b", RegexOption.IGNORE_CASE),
                Regex("\\bcredited\\s+to\\s+your\\s+account\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.95
        ),
        ExclusionRule(
            reason = "BALANCE_ALERT",
            patterns = listOf(
                Regex("\\bAvl\\s+Bal\\s+in\\b", RegexOption.IGNORE_CASE),
                Regex("\\bAvailable\\s+Balance\\s+in\\b", RegexOption.IGNORE_CASE),
                Regex("\\bbalance\\s+as\\s+on\\b", RegexOption.IGNORE_CASE),
                Regex("\\byour\\s+balance\\s+is\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.97
        ),
        ExclusionRule(
            reason = "BILL_DUE",
            patterns = listOf(
                Regex("\\bbill\\s+.*\\bdue\\b", RegexOption.IGNORE_CASE),
                Regex("\\bdue\\s+on\\b.*\\bbill\\b", RegexOption.IGNORE_CASE),
                Regex("\\bminimum\\s+amount\\s+due\\b", RegexOption.IGNORE_CASE),
                Regex("\\bpay\\s+your\\s+bill\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.96
        ),
        ExclusionRule(
            reason = "OFFER",
            patterns = listOf(
                Regex("\\bcashback\\b.*\\boffer\\b", RegexOption.IGNORE_CASE),
                Regex("\\bflat\\s+\\d+%\\s+off\\b", RegexOption.IGNORE_CASE),
                Regex("\\bT&C\\s+apply\\b", RegexOption.IGNORE_CASE),
                Regex("\\boffer\\b.*\\bvalid\\b", RegexOption.IGNORE_CASE),
                Regex("\\bexclusive\\s+offer\\b", RegexOption.IGNORE_CASE),
                Regex("\\bcoupon\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.97
        ),
        ExclusionRule(
            reason = "FUTURE_AUTO_DEBIT",
            patterns = listOf(
                Regex("\\bwill\\s+be\\s+auto\\s*debited\\b", RegexOption.IGNORE_CASE),
                Regex("\\bwill\\s+be\\s+debited\\b", RegexOption.IGNORE_CASE),
                Regex("\\bupcoming\\s+debit\\b", RegexOption.IGNORE_CASE),
                Regex("\\bE-?Mandate\\b", RegexOption.IGNORE_CASE),
                Regex("\\bplease\\s+maintain\\s+sufficient\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.95
        ),
        ExclusionRule(
            reason = "DECLINED",
            patterns = listOf(
                Regex("\\bdeclined\\b", RegexOption.IGNORE_CASE),
                Regex("\\btransaction\\s+failed\\b", RegexOption.IGNORE_CASE),
                Regex("\\bcould\\s+not\\s+be\\s+processed\\b", RegexOption.IGNORE_CASE),
                Regex("\\bunsuccessful\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.96
        ),
        ExclusionRule(
            reason = "EMI_CONVERSION",
            patterns = listOf(
                Regex("\\bconverted\\s+to\\s+EMI\\b", RegexOption.IGNORE_CASE),
                Regex("\\bEMI\\s+of\\s+Rs\\b", RegexOption.IGNORE_CASE),
                Regex("\\bEMI\\s+conversion\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.95
        ),
        ExclusionRule(
            reason = "FEE_OR_CHARGE",
            patterns = listOf(
                Regex("\\bfinance\\s+charge\\b", RegexOption.IGNORE_CASE),
                Regex("\\blate\\s+payment\\s+(fee|charge)\\b", RegexOption.IGNORE_CASE),
                Regex("\\binterest\\s+charge\\b", RegexOption.IGNORE_CASE),
                Regex("\\bGST\\b.*\\bcharge\\b", RegexOption.IGNORE_CASE),
                Regex("\\bfinance\\s+charge\\b.*\\bGST\\b", RegexOption.IGNORE_CASE),
                Regex("\\bcharge\\b.*\\bfor\\s+late\\s+payment\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.94
        ),
        ExclusionRule(
            reason = "CARD_PAYMENT",
            patterns = listOf(
                Regex("\\bpayment\\s+.*received\\s+towards\\b.*\\bCredit\\s+Card\\b", RegexOption.IGNORE_CASE),
                Regex("\\bpayment\\s+.*received\\s+towards\\b.*\\bCard\\b", RegexOption.IGNORE_CASE),
                Regex("\\bpayment\\s+received\\b.*\\bcredit\\s+card\\b", RegexOption.IGNORE_CASE),
                Regex("\\bthank\\s+you\\s+for\\s+your\\s+payment\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.96
        ),
        ExclusionRule(
            reason = "INVESTMENT",
            patterns = listOf(
                Regex("\\bSIP\\b.*\\bdebited\\b", RegexOption.IGNORE_CASE),
                Regex("\\bmutual\\s+fund\\b", RegexOption.IGNORE_CASE),
                Regex("\\bfolio\\b.*\\bdebited\\b", RegexOption.IGNORE_CASE),
                Regex("\\bSIP\\b.*\\bfund\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.95
        ),
        ExclusionRule(
            reason = "INSURANCE",
            patterns = listOf(
                Regex("\\bpremium\\b.*\\binsurance\\b", RegexOption.IGNORE_CASE),
                Regex("\\binsurance\\s+policy\\b", RegexOption.IGNORE_CASE),
                Regex("\\brenewal\\s+complete\\b", RegexOption.IGNORE_CASE),
                Regex("\\binsurance\\b.*\\bpremium\\b", RegexOption.IGNORE_CASE),
            ),
            confidence = 0.95
        ),
    )

    fun findExclusion(smsBody: String): Pair<String, Double>? {
        for (rule in rules) {
            for (pattern in rule.patterns) {
                if (pattern.containsMatchIn(smsBody)) {
                    return Pair(rule.reason, rule.confidence)
                }
            }
        }
        return null
    }
}
