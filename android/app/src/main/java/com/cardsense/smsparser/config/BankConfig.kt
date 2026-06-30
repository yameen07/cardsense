package com.cardsense.smsparser.config

data class BankPattern(
    val bankName: String,
    val patterns: List<Regex>,
    val fintechBranding: String? = null
)

object BankConfig {
    val banks: List<BankPattern> = listOf(
        BankPattern(
            bankName = "HDFC Bank",
            patterns = listOf(
                Regex("HDFC\\s+Bank", RegexOption.IGNORE_CASE),
                Regex("HDFC\\s+Card", RegexOption.IGNORE_CASE),
                Regex("HDFCBK", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "ICICI Bank",
            patterns = listOf(
                Regex("ICICI\\s+Bank", RegexOption.IGNORE_CASE),
                Regex("ICICI\\s+Credit\\s+Card", RegexOption.IGNORE_CASE),
                Regex("ICICIB", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "Axis Bank",
            patterns = listOf(
                Regex("Axis\\s+Bank", RegexOption.IGNORE_CASE),
                Regex("AXISB", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "YES Bank",
            patterns = listOf(
                Regex("YES\\s+BANK", RegexOption.IGNORE_CASE),
                Regex("YESBNK", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "SBI",
            patterns = listOf(
                Regex("\\bSBI\\b", RegexOption.IGNORE_CASE),
                Regex("State\\s+Bank", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "Kotak Mahindra Bank",
            patterns = listOf(
                Regex("Kotak", RegexOption.IGNORE_CASE),
                Regex("KOTAKB", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "IndusInd Bank",
            patterns = listOf(
                Regex("IndusInd", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "RBL Bank",
            patterns = listOf(
                Regex("RBL\\s+Bank", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "IDFC First Bank",
            patterns = listOf(
                Regex("IDFC", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "Punjab National Bank",
            patterns = listOf(
                Regex("PNB\\b", RegexOption.IGNORE_CASE),
                Regex("Punjab\\s+National", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "Bank of Baroda",
            patterns = listOf(
                Regex("Bank\\s+of\\s+Baroda", RegexOption.IGNORE_CASE),
                Regex("\\bBOB\\b"),
            )
        ),
        BankPattern(
            bankName = "Canara Bank",
            patterns = listOf(
                Regex("Canara\\s+Bank", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "Union Bank",
            patterns = listOf(
                Regex("Union\\s+Bank", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "Standard Chartered",
            patterns = listOf(
                Regex("Standard\\s+Chartered", RegexOption.IGNORE_CASE),
                Regex("StanChart", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "Citibank",
            patterns = listOf(
                Regex("Citibank", RegexOption.IGNORE_CASE),
                Regex("\\bCiti\\b", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "HSBC",
            patterns = listOf(
                Regex("\\bHSBC\\b", RegexOption.IGNORE_CASE),
            )
        ),
        BankPattern(
            bankName = "American Express",
            patterns = listOf(
                Regex("Amex", RegexOption.IGNORE_CASE),
                Regex("American\\s+Express", RegexOption.IGNORE_CASE),
            )
        ),
    )

    data class FintechMapping(
        val fintechPattern: Regex,
        val issuerBank: String
    )

    val fintechMappings: List<FintechMapping> = listOf(
        FintechMapping(
            fintechPattern = Regex("Jupiter|Edge\\s+Federal", RegexOption.IGNORE_CASE),
            issuerBank = "Federal Bank"
        ),
        FintechMapping(
            fintechPattern = Regex("Fi\\s+Money|Fi\\s+Federal", RegexOption.IGNORE_CASE),
            issuerBank = "Federal Bank"
        ),
        FintechMapping(
            fintechPattern = Regex("BOBCARD", RegexOption.IGNORE_CASE),
            issuerBank = "BOBCARD (Bank of Baroda)"
        ),
        FintechMapping(
            fintechPattern = Regex("Slice", RegexOption.IGNORE_CASE),
            issuerBank = "SBI"
        ),
        FintechMapping(
            fintechPattern = Regex("OneCard", RegexOption.IGNORE_CASE),
            issuerBank = "Federal Bank"
        ),
        FintechMapping(
            fintechPattern = Regex("Uni\\s+Card", RegexOption.IGNORE_CASE),
            issuerBank = "SBI"
        ),
        FintechMapping(
            fintechPattern = Regex("PayTM.*HDFC|HDFC.*PayTM", RegexOption.IGNORE_CASE),
            issuerBank = "HDFC Bank"
        ),
        FintechMapping(
            fintechPattern = Regex("Amazon\\s+Pay.*ICICI|ICICI.*Amazon\\s+Pay", RegexOption.IGNORE_CASE),
            issuerBank = "ICICI Bank"
        ),
        FintechMapping(
            fintechPattern = Regex("Flipkart.*Axis|Axis.*Flipkart", RegexOption.IGNORE_CASE),
            issuerBank = "Axis Bank"
        ),
    )

    fun detectBank(smsBody: String): String? {
        for (mapping in fintechMappings) {
            if (mapping.fintechPattern.containsMatchIn(smsBody)) {
                return mapping.issuerBank
            }
        }

        for (bank in banks) {
            for (pattern in bank.patterns) {
                if (pattern.containsMatchIn(smsBody)) {
                    return bank.bankName
                }
            }
        }

        return null
    }
}
