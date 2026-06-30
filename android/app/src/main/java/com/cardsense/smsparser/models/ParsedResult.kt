package com.cardsense.smsparser.models

data class ParsedResult(
    val rawSms: String,
    val decision: Decision,
    val excludeReason: String? = null,
    val transaction: Transaction? = null,
    val confidence: Double
)

enum class Decision {
    INCLUDE, EXCLUDE
}

data class Transaction(
    val amount: Double,
    val currency: String,
    val bank: String,
    val cardLastFour: String?,
    val merchant: String?,
    val type: TransactionType,
    val date: String?
)

enum class TransactionType {
    DEBIT, CREDIT, REFUND
}
