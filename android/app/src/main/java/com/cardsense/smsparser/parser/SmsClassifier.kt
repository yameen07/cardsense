package com.cardsense.smsparser.parser

import com.cardsense.smsparser.config.ExclusionRules

data class ClassificationResult(
    val isCreditCardTransaction: Boolean,
    val excludeReason: String?,
    val confidence: Double,
    val isRefund: Boolean = false
)

object SmsClassifier {

    private val creditCardIndicators = listOf(
        Regex("Credit\\s+Card", RegexOption.IGNORE_CASE),
        Regex("\\bCC\\b"),
        Regex("\\bAvl\\s+Lim(?:it)?\\b", RegexOption.IGNORE_CASE),
        Regex("\\bAvailable\\s+Limit\\b", RegexOption.IGNORE_CASE),
        Regex("\\bBLOCK\\s+CC\\b", RegexOption.IGNORE_CASE),
    )

    private val refundIndicators = listOf(
        Regex("\\bRefund\\b", RegexOption.IGNORE_CASE),
        Regex("\\breversal\\b", RegexOption.IGNORE_CASE),
        Regex("\\bcredited\\s+to\\s+your\\b.*\\bCard\\b", RegexOption.IGNORE_CASE),
    )

    private val spendIndicators = listOf(
        Regex("\\bspent\\b", RegexOption.IGNORE_CASE),
        Regex("\\bspend\\b", RegexOption.IGNORE_CASE),
        Regex("\\btransaction\\b.*\\bat\\b", RegexOption.IGNORE_CASE),
        Regex("\\bdebited\\b.*\\bCard\\b", RegexOption.IGNORE_CASE),
    )

    private val accountDebitWithoutCard = listOf(
        Regex("\\bA/?c\\b.*\\bdebited\\b.*(?!Card)", RegexOption.IGNORE_CASE),
        Regex("\\bdebited\\s+from\\s+A/?c\\b", RegexOption.IGNORE_CASE),
        Regex("\\bdebited\\s+from\\s+your\\s+(?:savings?|current)\\s+account\\b", RegexOption.IGNORE_CASE),
    )

    fun classify(smsBody: String): ClassificationResult {
        if (smsBody.length < 20) {
            return ClassificationResult(
                isCreditCardTransaction = false,
                excludeReason = "MALFORMED_SMS",
                confidence = 0.1
            )
        }

        val exclusion = ExclusionRules.findExclusion(smsBody)
        if (exclusion != null) {
            return ClassificationResult(
                isCreditCardTransaction = false,
                excludeReason = exclusion.first,
                confidence = exclusion.second
            )
        }

        val hasCreditCardIndicator = creditCardIndicators.any { it.containsMatchIn(smsBody) }
        val isRefund = refundIndicators.any { it.containsMatchIn(smsBody) }
        val hasSpendIndicator = spendIndicators.any { it.containsMatchIn(smsBody) }

        if (isRefund && hasCreditCardKeyword(smsBody)) {
            return ClassificationResult(
                isCreditCardTransaction = true,
                excludeReason = null,
                confidence = 0.92,
                isRefund = true
            )
        }

        if (hasCreditCardIndicator && hasSpendIndicator) {
            return ClassificationResult(
                isCreditCardTransaction = true,
                excludeReason = null,
                confidence = 0.95
            )
        }

        if (hasCreditCardIndicator) {
            return ClassificationResult(
                isCreditCardTransaction = true,
                excludeReason = null,
                confidence = 0.88
            )
        }

        val isAccountDebit = accountDebitWithoutCard.any { it.containsMatchIn(smsBody) }
        if (isAccountDebit && !hasCreditCardIndicator) {
            return ClassificationResult(
                isCreditCardTransaction = false,
                excludeReason = "SAVINGS_ACCOUNT",
                confidence = 0.85
            )
        }

        if (hasSpendIndicator && hasCardReference(smsBody)) {
            return ClassificationResult(
                isCreditCardTransaction = true,
                excludeReason = null,
                confidence = 0.75
            )
        }

        return ClassificationResult(
            isCreditCardTransaction = false,
            excludeReason = "LOW_CONFIDENCE",
            confidence = 0.3
        )
    }

    private fun hasCreditCardKeyword(smsBody: String): Boolean {
        return Regex("\\bCard\\b", RegexOption.IGNORE_CASE).containsMatchIn(smsBody)
    }

    private fun hasCardReference(smsBody: String): Boolean {
        return Regex("\\bCard\\b.*\\b(?:XX|xx|\\*\\*)\\d{4}\\b", RegexOption.IGNORE_CASE)
            .containsMatchIn(smsBody) ||
            Regex("\\b(?:XX|xx|\\*\\*)\\d{4}\\b.*\\bCard\\b", RegexOption.IGNORE_CASE)
                .containsMatchIn(smsBody)
    }
}
