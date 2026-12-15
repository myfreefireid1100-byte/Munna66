package com.example.domain.model

enum class Provider(val displayName: String, val shortCode: String) {
    BKASH("bKash", "BK"),
    NAGAD("Nagad", "NG"),
    ROCKET("Rocket", "RK"),
    UPAY("Upay", "UP"),
    UNKNOWN("Unknown", "UN")
}

enum class TransactionType(val displayName: String) {
    CASH_IN("Cash In"),
    SEND_MONEY("Send Money"),
    RECEIVE_MONEY("Receive Money"),
    PAYMENT("Payment"),
    MOBILE_RECHARGE("Mobile Recharge"),
    CASH_OUT("Cash Out"),
    PAY_BILL("Pay Bill"),
    CASHBACK("Cashback"),
    UDDOKTA_CASH_IN("Uddokta Cash-In"),
    UNKNOWN("Unknown")
}

enum class TransactionDirection {
    CREDIT,
    DEBIT
}

enum class TransactionStatus(val displayName: String) {
    PENDING_SYNC("Pending Sync"),
    SENT("Sent"),
    FAILED("Failed"),
    PENDING_APPROVAL("Pending"),
    APPROVED("Approved")
}

enum class SourceLayer(val displayName: String) {
    MANIFEST_RECEIVER("Manifest (Layer 1)"),
    RUNTIME_RECEIVER("Service Runtime (Layer 2)"),
    CONTENT_OBSERVER("ContentObserver (Layer 3)"),
    MANUAL_TEST("Test Simulation")
}

data class ParsedTransaction(
    val provider: Provider,
    val subType: TransactionType,
    val direction: TransactionDirection,
    val amount: Double,
    val fee: Double,
    val balanceAfter: Double,
    val trxId: String?,
    val counterpartyPhone: String?,
    val merchantName: String?,
    val smsTimestamp: String,
    val rawMessage: String,
    val isFallback: Boolean = false
)
