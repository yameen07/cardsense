package com.cardsense.smsparser.config

data class CurrencyPattern(
    val code: String,
    val patterns: List<Regex>
)

object CurrencyConfig {
    val currencies: List<CurrencyPattern> = listOf(
        CurrencyPattern(
            code = "INR",
            patterns = listOf(
                Regex("\\bINR\\b", RegexOption.IGNORE_CASE),
                Regex("\\bRs\\.?\\s*", RegexOption.IGNORE_CASE),
                Regex("₹"),
            )
        ),
        CurrencyPattern(
            code = "USD",
            patterns = listOf(
                Regex("\\bUSD\\b", RegexOption.IGNORE_CASE),
                Regex("\\$\\s*"),
            )
        ),
        CurrencyPattern(
            code = "EUR",
            patterns = listOf(
                Regex("\\bEUR\\b", RegexOption.IGNORE_CASE),
                Regex("€\\s*"),
            )
        ),
        CurrencyPattern(
            code = "GBP",
            patterns = listOf(
                Regex("\\bGBP\\b", RegexOption.IGNORE_CASE),
                Regex("£\\s*"),
            )
        ),
        CurrencyPattern(
            code = "AED",
            patterns = listOf(
                Regex("\\bAED\\b", RegexOption.IGNORE_CASE),
            )
        ),
        CurrencyPattern(
            code = "SGD",
            patterns = listOf(
                Regex("\\bSGD\\b", RegexOption.IGNORE_CASE),
            )
        ),
    )

    private val amountWithCurrencyPatterns: List<Pair<Regex, String>> = listOf(
        Pair(Regex("USD\\s*([\\d,]+\\.?\\d*)", RegexOption.IGNORE_CASE), "USD"),
        Pair(Regex("EUR\\s*([\\d,]+\\.?\\d*)", RegexOption.IGNORE_CASE), "EUR"),
        Pair(Regex("GBP\\s*([\\d,]+\\.?\\d*)", RegexOption.IGNORE_CASE), "GBP"),
        Pair(Regex("AED\\s*([\\d,]+\\.?\\d*)", RegexOption.IGNORE_CASE), "AED"),
        Pair(Regex("SGD\\s*([\\d,]+\\.?\\d*)", RegexOption.IGNORE_CASE), "SGD"),
        Pair(Regex("INR\\s*([\\d,]+\\.?\\d*)", RegexOption.IGNORE_CASE), "INR"),
        Pair(Regex("Rs\\.?\\s*([\\d,]+\\.?\\d*)", RegexOption.IGNORE_CASE), "INR"),
        Pair(Regex("₹\\s*([\\d,]+\\.?\\d*)"), "INR"),
    )

    fun detectCurrencyAndAmount(smsBody: String): Pair<String, Double>? {
        for ((pattern, currency) in amountWithCurrencyPatterns) {
            val match = pattern.find(smsBody)
            if (match != null) {
                val amountStr = match.groupValues[1].replace(",", "")
                val amount = amountStr.toDoubleOrNull()
                if (amount != null && amount > 0) {
                    return Pair(currency, amount)
                }
            }
        }
        return null
    }

    fun detectCurrency(smsBody: String): String {
        for (currency in currencies) {
            for (pattern in currency.patterns) {
                if (pattern.containsMatchIn(smsBody)) {
                    return currency.code
                }
            }
        }
        return "INR"
    }
}
