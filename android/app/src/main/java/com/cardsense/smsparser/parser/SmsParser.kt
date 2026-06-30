package com.cardsense.smsparser.parser

import com.cardsense.smsparser.models.Decision
import com.cardsense.smsparser.models.ParsedResult

object SmsParser {

    fun parseSms(smsList: List<String>): List<ParsedResult> {
        return smsList.map { parseSingle(it) }
    }

    fun parseSingle(smsBody: String): ParsedResult {
        val classification = SmsClassifier.classify(smsBody)

        if (!classification.isCreditCardTransaction) {
            return ParsedResult(
                rawSms = smsBody,
                decision = Decision.EXCLUDE,
                excludeReason = classification.excludeReason ?: "LOW_CONFIDENCE",
                transaction = null,
                confidence = classification.confidence
            )
        }

        val transaction = TransactionExtractor.extract(smsBody, classification.isRefund)

        if (transaction == null) {
            return ParsedResult(
                rawSms = smsBody,
                decision = Decision.EXCLUDE,
                excludeReason = "MALFORMED_SMS",
                transaction = null,
                confidence = 0.2
            )
        }

        var confidence = classification.confidence

        if (transaction.cardLastFour == null) confidence -= 0.05
        if (transaction.merchant == null) confidence -= 0.05
        if (transaction.date == null) confidence -= 0.05
        if (transaction.bank == "Unknown") confidence -= 0.10

        confidence = confidence.coerceIn(0.0, 1.0)

        return ParsedResult(
            rawSms = smsBody,
            decision = Decision.INCLUDE,
            excludeReason = null,
            transaction = transaction,
            confidence = confidence
        )
    }
}
