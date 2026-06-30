package com.cardsense.smsparser.parser

import com.cardsense.smsparser.config.BankConfig
import com.cardsense.smsparser.config.CurrencyConfig
import com.cardsense.smsparser.models.Transaction
import com.cardsense.smsparser.models.TransactionType

object TransactionExtractor {

    fun extract(smsBody: String, isRefund: Boolean): Transaction? {
        val currencyAndAmount = CurrencyConfig.detectCurrencyAndAmount(smsBody)
            ?: return null

        val (currency, amount) = currencyAndAmount
        val bank = BankConfig.detectBank(smsBody) ?: "Unknown"
        val cardLastFour = extractCardLastFour(smsBody)
        val merchant = extractMerchant(smsBody)
        val date = extractDate(smsBody)
        val type = when {
            isRefund -> TransactionType.REFUND
            else -> TransactionType.DEBIT
        }

        return Transaction(
            amount = amount,
            currency = currency,
            bank = bank,
            cardLastFour = cardLastFour,
            merchant = merchant,
            type = type,
            date = date
        )
    }

    private val cardLastFourPatterns = listOf(
        Regex("(?:Card|CC)\\s*(?:no\\.?\\s*)?(?:ending\\s*(?:in\\s*)?)?(?:XX|xx|\\*\\*|\\*)?(\\d{4})\\b", RegexOption.IGNORE_CASE),
        Regex("(?:XX|xx|\\*\\*|\\*)(\\d{4})\\b"),
        Regex("\\bending\\s+(?:in\\s+)?(?:XX|xx)?(\\d{4})\\b", RegexOption.IGNORE_CASE),
    )

    private fun extractCardLastFour(smsBody: String): String? {
        for (pattern in cardLastFourPatterns) {
            val match = pattern.find(smsBody)
            if (match != null) {
                return match.groupValues[1]
            }
        }
        return null
    }

    private val merchantPatterns = listOf(
        Regex("\\bat\\s+(.+?)\\s+on\\s+\\d", RegexOption.IGNORE_CASE),
        Regex("\\bto\\s+(.+?)\\s+on\\s+(?:your|\\d)", RegexOption.IGNORE_CASE),
        Regex("\\bat\\s+(.+?)\\s*\\.\\s*(?:Avl|Available)", RegexOption.IGNORE_CASE),
        Regex("\\bat\\s+(.+?)(?:\\s+was\\s+declined)", RegexOption.IGNORE_CASE),
        Regex("\\bfrom\\s+(.+?)\\s+on\\s+\\d", RegexOption.IGNORE_CASE),
        Regex("\\bto\\s+(.+?)\\s+on\\s+\\d", RegexOption.IGNORE_CASE),
    )

    private fun extractMerchant(smsBody: String): String? {
        for (pattern in merchantPatterns) {
            val match = pattern.find(smsBody)
            if (match != null) {
                var merchant = match.groupValues[1].trim()
                merchant = merchant.replace(Regex("\\s+"), " ")
                merchant = merchant.replace(Regex("^(your\\s+)?", RegexOption.IGNORE_CASE), "")
                merchant = merchant.trim('.', ',', ' ')
                if (merchant.isNotBlank() && merchant.length > 1) {
                    return merchant.uppercase()
                }
            }
        }
        return null
    }

    private val datePatterns = listOf(
        Regex("(\\d{2})[-/](\\d{2})[-/](\\d{4})"),
        Regex("(\\d{2})[-/](\\d{2})[-/](\\d{2})\\b"),
        Regex("(\\d{2})[-\\s]([A-Za-z]{3})[-\\s](\\d{4})"),
        Regex("(\\d{2})[-\\s]([A-Za-z]{3})[-\\s](\\d{2})\\b"),
    )

    private val monthMap = mapOf(
        "JAN" to "01", "FEB" to "02", "MAR" to "03", "APR" to "04",
        "MAY" to "05", "JUN" to "06", "JUL" to "07", "AUG" to "08",
        "SEP" to "09", "OCT" to "10", "NOV" to "11", "DEC" to "12"
    )

    private fun extractDate(smsBody: String): String? {
        for (pattern in datePatterns) {
            val match = pattern.find(smsBody) ?: continue
            return try {
                when (match.groupValues.size) {
                    4 -> {
                        val part1 = match.groupValues[1]
                        val part2 = match.groupValues[2]
                        val part3 = match.groupValues[3]

                        val month: String
                        val day: String
                        val year: String

                        if (part2.any { it.isLetter() }) {
                            day = part1.padStart(2, '0')
                            month = monthMap[part2.uppercase()] ?: return null
                            year = if (part3.length == 2) "20$part3" else part3
                        } else {
                            day = part1.padStart(2, '0')
                            month = part2.padStart(2, '0')
                            year = if (part3.length == 2) "20$part3" else part3
                        }

                        "$year-$month-$day"
                    }
                    else -> null
                }
            } catch (e: Exception) {
                null
            }
        }
        return null
    }
}
