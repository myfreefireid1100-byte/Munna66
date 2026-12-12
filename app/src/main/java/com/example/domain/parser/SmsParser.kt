package com.example.domain.parser

import com.example.domain.model.ParsedTransaction
import com.example.domain.model.Provider
import com.example.domain.model.TransactionDirection
import com.example.domain.model.TransactionType
import java.util.regex.Pattern

object SmsParser {

    // bKash Uddokta Cash-In
    // e.g. Cash In Received. Amount: Tk 2000.00 Uddokta: 01327109651 TxnID: 747DF0AU Balance: 2017.02 29/07/2025 19:31
    private val BKASH_UDDOKTA_PATTERN = Pattern.compile(
        "(?:Cash\\s*In\\s*Received\\.\\s*)?Amount:\\s*Tk\\s*?([\\d,]+(?:\\.\\d{2})?)\\s+Uddokta:\\s*(\\d+)\\s+(?:TxnID|TrxID|TxnId|Txnld):?\\s*(\\w+)\\s+Balance:\\s*(?:Tk\\s*)?([\\d,.]+)\\s+([\\d/]+ [\\d:]+)",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Cash In
    // e.g. Cash In Tk 500.00 from 01835382899 successful. Fee Tk 0.00. Balance Tk 504.82. TrxID BLR0EPTJ80 at 27/12/2024 17:31.
    private val BKASH_CASH_IN_PATTERN = Pattern.compile(
        "Cash In Tk\\s*([\\d,]+(?:\\.\\d{2})?)\\s+from\\s+(\\d+)\\s+successful\\..*?Balance Tk\\s*([\\d,]+(?:\\.\\d{2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Send Money
    // e.g. You have sent Tk 300.00 to 01765432109. Charge Tk 5.00. Balance Tk 1248.50. TrxID SND7PLQ29 at 04/03/2025 09:12.
    private val BKASH_SEND_MONEY_PATTERN = Pattern.compile(
        "You have sent Tk\\s*([\\d,]+(?:\\.\\d{2})?)\\s+to\\s+(\\d+)\\..*?Balance Tk\\s*([\\d,]+(?:\\.\\d{2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Receive Money
    // e.g. You received Tk 1500.00 from 01928374655. Balance Tk 2050.00. TrxID RCV98QPL0 at 11/05/2025 08:41.
    private val BKASH_RECEIVE_MONEY_PATTERN = Pattern.compile(
        "You received Tk\\s*([\\d,]+(?:\\.\\d{2})?)\\s+from\\s+(\\d+)\\..*?Balance Tk\\s*([\\d,]+(?:\\.\\d{2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Payment
    // e.g. Payment Tk 650.00 to Daraz. Balance Tk 1299.00. TrxID PMT91KDW2 at 18/02/2025 14:21.
    private val BKASH_PAYMENT_PATTERN = Pattern.compile(
        "Payment Tk\\s*([\\d,]+(?:\\.\\d{2})?)\\s+to\\s+([^.]+)\\.\\s*Balance Tk\\s*([\\d,]+(?:\\.\\d{2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Nagad Cash In
    // e.g. Cash-In from A/C: ***538 Tk4,550.00 Fee: Tk40.95, Your A/C Balance: Tk4,511.78. Txnld: 5387510759 Date: 11-MAY-25 07:49:46 am.
    private val NAGAD_CASH_IN_PATTERN = Pattern.compile(
        "Cash-In from A/C:\\s*\\*+(\\d+)\\s+Tk\\s*?([\\d,]+(?:\\.\\d{2})?)\\s+(?:Fee|Charge):\\s*Tk\\s*?([\\d.]+),?\\s*Your A/C Balance:\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn[LlI]d:?\\s*(\\w+)\\s+Date:\\s*([\\d\\-A-Za-z: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Nagad Send Money
    // e.g. You have sent Tk 850.00 to 01823456789. Fee Tk 5.00. Balance Tk 3200.40. TxnID: NGD72PLQ9 Date: 22-APR-25 12:19 PM.
    private val NAGAD_SEND_MONEY_PATTERN = Pattern.compile(
        "You have sent Tk\\s*?([\\d,]+(?:\\.\\d{2})?)\\s+to\\s+(\\d+)\\..*?Balance\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn[LlI]d:?\\s*(\\w+)\\s+Date:\\s*([\\d\\-A-Za-z: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Nagad Receive Money
    // e.g. You have received Tk 1200.00 from 01755667788. Balance Tk 3500.20. TxnId: NGD552KF0 Date: 10-MAR-25 09:11 PM.
    private val NAGAD_RECEIVE_MONEY_PATTERN = Pattern.compile(
        "You have received Tk\\s*?([\\d,]+(?:\\.\\d{2})?)\\s+from\\s+(\\d+)\\..*?Balance\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn[LlI]d:?\\s*(\\w+)\\s+Date:\\s*([\\d\\-A-Za-z: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Rocket Cash In
    // e.g. You have received Tk 900.00 from 01987654321. Your balance is Tk 1750.50. Txn ID: RCK72LQ90 at 25/05/2025 11:17.
    private val ROCKET_CASH_IN_PATTERN = Pattern.compile(
        "You have received Tk\\s*([\\d,]+(?:\\.\\d{2})?)\\s+from\\s+(\\d+)\\.\\s*Your balance is\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn ID:\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Rocket Payment
    // e.g. Payment Tk 300.00 to Biller: GP. Balance Tk 940.75. Txn ID: DBBL91PWQ0 at 14/04/2025 10:29.
    private val ROCKET_PAYMENT_PATTERN = Pattern.compile(
        "Payment Tk\\s*([\\d,]+(?:\\.\\d{2})?)\\s+to Biller:\\s*([^.]+)\\.\\s*Balance\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn ID:\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Optional Fee/Charge Regex (supports Fee Tk, Charge Tk, Fee: Tk, Charge: Tk with or without space)
    private val OPTIONAL_FEE_PATTERN = Pattern.compile("(?:Fee|Charge)\\s*:?\\s*Tk\\s*?([\\d,]+(?:\\.\\d{1,2})?)", Pattern.CASE_INSENSITIVE)

    fun parse(sender: String, rawBody: String, defaultTimestamp: Long = System.currentTimeMillis()): ParsedTransaction {
        val s = sender.trim()
        val body = rawBody.trim()

        val provider = when {
            s.contains("bKash", ignoreCase = true) || body.contains("bKash", ignoreCase = true) || body.contains("Uddokta:", ignoreCase = true) -> Provider.BKASH
            s.contains("Nagad", ignoreCase = true) || body.contains("Nagad", ignoreCase = true) -> Provider.NAGAD
            s.contains("Rocket", ignoreCase = true) || s.contains("DBBL", ignoreCase = true) || body.contains("Rocket", ignoreCase = true) -> Provider.ROCKET
            else -> Provider.UNKNOWN
        }

        val parsed = when (provider) {
            Provider.BKASH -> parseBkash(body)
            Provider.NAGAD -> parseNagad(body)
            Provider.ROCKET -> parseRocket(body)
            Provider.UNKNOWN -> {
                // Try each provider parser if unknown sender
                parseBkash(body) ?: parseNagad(body) ?: parseRocket(body)
            }
        }

        if (parsed != null) {
            return parsed
        }

        // Fallback rule (B.4):
        // If sender matches a known provider or message contains "Tk" and a number but no regex matches
        return parseFallback(provider, body, defaultTimestamp)
    }

    private fun parseBkash(body: String): ParsedTransaction? {
        // Priority 1: Uddokta Cash-In (check specific Uddokta phrase first)
        if (body.contains("Uddokta:", ignoreCase = true)) {
            val matcher = BKASH_UDDOKTA_PATTERN.matcher(body)
            if (matcher.find()) {
                val amount = cleanDouble(matcher.group(1))
                val counterparty = matcher.group(2)
                val trxId = matcher.group(3)
                val balance = cleanDouble(matcher.group(4))
                val date = matcher.group(5)?.trim()?.removeSuffix(".") ?: ""
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.UDDOKTA_CASH_IN,
                    direction = TransactionDirection.CREDIT,
                    amount = amount,
                    fee = 0.0,
                    balanceAfter = balance,
                    trxId = trxId,
                    counterpartyPhone = counterparty,
                    merchantName = null,
                    smsTimestamp = date,
                    rawMessage = body
                )
            }
        }

        // Priority 2: Cash In
        if (body.contains("Cash In", ignoreCase = true)) {
            val matcher = BKASH_CASH_IN_PATTERN.matcher(body)
            if (matcher.find()) {
                val amount = cleanDouble(matcher.group(1))
                val counterparty = matcher.group(2)
                val balance = cleanDouble(matcher.group(3))
                val trxId = matcher.group(4)
                val date = matcher.group(5)?.trim()?.removeSuffix(".") ?: ""
                val fee = extractFee(body)
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.CASH_IN,
                    direction = TransactionDirection.CREDIT,
                    amount = amount,
                    fee = fee,
                    balanceAfter = balance,
                    trxId = trxId,
                    counterpartyPhone = counterparty,
                    merchantName = null,
                    smsTimestamp = date,
                    rawMessage = body
                )
            }
        }

        // Priority 3: Send Money
        if (body.contains("You have sent", ignoreCase = true)) {
            val matcher = BKASH_SEND_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                val amount = cleanDouble(matcher.group(1))
                val counterparty = matcher.group(2)
                val balance = cleanDouble(matcher.group(3))
                val trxId = matcher.group(4)
                val date = matcher.group(5)?.trim()?.removeSuffix(".") ?: ""
                val fee = extractFee(body)
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.SEND_MONEY,
                    direction = TransactionDirection.DEBIT,
                    amount = amount,
                    fee = fee,
                    balanceAfter = balance,
                    trxId = trxId,
                    counterpartyPhone = counterparty,
                    merchantName = null,
                    smsTimestamp = date,
                    rawMessage = body
                )
            }
        }

        // Priority 4: Receive Money
        if (body.contains("You received", ignoreCase = true)) {
            val matcher = BKASH_RECEIVE_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                val amount = cleanDouble(matcher.group(1))
                val counterparty = matcher.group(2)
                val balance = cleanDouble(matcher.group(3))
                val trxId = matcher.group(4)
                val date = matcher.group(5)?.trim()?.removeSuffix(".") ?: ""
                val fee = extractFee(body)
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.RECEIVE_MONEY,
                    direction = TransactionDirection.CREDIT,
                    amount = amount,
                    fee = fee,
                    balanceAfter = balance,
                    trxId = trxId,
                    counterpartyPhone = counterparty,
                    merchantName = null,
                    smsTimestamp = date,
                    rawMessage = body
                )
            }
        }

        // Priority 5: Payment
        if (body.contains("Payment", ignoreCase = true)) {
            val matcher = BKASH_PAYMENT_PATTERN.matcher(body)
            if (matcher.find()) {
                val amount = cleanDouble(matcher.group(1))
                val merchant = matcher.group(2)?.trim()
                val balance = cleanDouble(matcher.group(3))
                val trxId = matcher.group(4)
                val date = matcher.group(5)?.trim()?.removeSuffix(".") ?: ""
                val fee = extractFee(body)
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.PAYMENT,
                    direction = TransactionDirection.DEBIT,
                    amount = amount,
                    fee = fee,
                    balanceAfter = balance,
                    trxId = trxId,
                    counterpartyPhone = null,
                    merchantName = merchant,
                    smsTimestamp = date,
                    rawMessage = body
                )
            }
        }

        return null
    }

    private fun parseNagad(body: String): ParsedTransaction? {
        // Priority 1: Cash In
        if (body.contains("Cash-In", ignoreCase = true) || body.contains("Cash In", ignoreCase = true)) {
            val matcher = NAGAD_CASH_IN_PATTERN.matcher(body)
            if (matcher.find()) {
                val account = matcher.group(1)
                val amount = cleanDouble(matcher.group(2))
                val fee = cleanDouble(matcher.group(3))
                val balance = cleanDouble(matcher.group(4))
                val trxId = matcher.group(5)
                val date = matcher.group(6)?.trim()?.removeSuffix(".") ?: ""
                return ParsedTransaction(
                    provider = Provider.NAGAD,
                    subType = TransactionType.CASH_IN,
                    direction = TransactionDirection.CREDIT,
                    amount = amount,
                    fee = fee,
                    balanceAfter = balance,
                    trxId = trxId,
                    counterpartyPhone = account,
                    merchantName = null,
                    smsTimestamp = date,
                    rawMessage = body
                )
            }
        }

        // Priority 2: Send Money
        if (body.contains("You have sent", ignoreCase = true)) {
            val matcher = NAGAD_SEND_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                val amount = cleanDouble(matcher.group(1))
                val recipient = matcher.group(2)
                val fee = extractFee(body)
                val balance = cleanDouble(matcher.group(3))
                val trxId = matcher.group(4)
                val date = matcher.group(5)?.trim()?.removeSuffix(".") ?: ""
                return ParsedTransaction(
                    provider = Provider.NAGAD,
                    subType = TransactionType.SEND_MONEY,
                    direction = TransactionDirection.DEBIT,
                    amount = amount,
                    fee = fee,
                    balanceAfter = balance,
                    trxId = trxId,
                    counterpartyPhone = recipient,
                    merchantName = null,
                    smsTimestamp = date,
                    rawMessage = body
                )
            }
        }

        // Priority 3: Receive Money
        if (body.contains("You have received", ignoreCase = true)) {
            val matcher = NAGAD_RECEIVE_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                val amount = cleanDouble(matcher.group(1))
                val sender = matcher.group(2)
                val balance = cleanDouble(matcher.group(3))
                val trxId = matcher.group(4)
                val date = matcher.group(5)?.trim()?.removeSuffix(".") ?: ""
                val fee = extractFee(body)
                return ParsedTransaction(
                    provider = Provider.NAGAD,
                    subType = TransactionType.RECEIVE_MONEY,
                    direction = TransactionDirection.CREDIT,
                    amount = amount,
                    fee = fee,
                    balanceAfter = balance,
                    trxId = trxId,
                    counterpartyPhone = sender,
                    merchantName = null,
                    smsTimestamp = date,
                    rawMessage = body
                )
            }
        }

        return null
    }

    private fun parseRocket(body: String): ParsedTransaction? {
        // Priority 1: Cash In
        if (body.contains("You have received", ignoreCase = true) || body.contains("received Tk", ignoreCase = true)) {
            val matcher = ROCKET_CASH_IN_PATTERN.matcher(body)
            if (matcher.find()) {
                val amount = cleanDouble(matcher.group(1))
                val counterparty = matcher.group(2)
                val balance = cleanDouble(matcher.group(3))
                val trxId = matcher.group(4)
                val date = matcher.group(5)?.trim()?.removeSuffix(".") ?: ""
                val fee = extractFee(body)
                return ParsedTransaction(
                    provider = Provider.ROCKET,
                    subType = TransactionType.CASH_IN,
                    direction = TransactionDirection.CREDIT,
                    amount = amount,
                    fee = fee,
                    balanceAfter = balance,
                    trxId = trxId,
                    counterpartyPhone = counterparty,
                    merchantName = null,
                    smsTimestamp = date,
                    rawMessage = body
                )
            }
        }

        // Priority 2: Payment
        if (body.contains("Payment", ignoreCase = true) && body.contains("Biller", ignoreCase = true)) {
            val matcher = ROCKET_PAYMENT_PATTERN.matcher(body)
            if (matcher.find()) {
                val amount = cleanDouble(matcher.group(1))
                val biller = matcher.group(2)?.trim()
                val balance = cleanDouble(matcher.group(3))
                val trxId = matcher.group(4)
                val date = matcher.group(5)?.trim()?.removeSuffix(".") ?: ""
                val fee = extractFee(body)
                return ParsedTransaction(
                    provider = Provider.ROCKET,
                    subType = TransactionType.PAYMENT,
                    direction = TransactionDirection.DEBIT,
                    amount = amount,
                    fee = fee,
                    balanceAfter = balance,
                    trxId = trxId,
                    counterpartyPhone = null,
                    merchantName = biller,
                    smsTimestamp = date,
                    rawMessage = body
                )
            }
        }

        return null
    }

    private fun parseFallback(provider: Provider, body: String, timestamp: Long): ParsedTransaction {
        // Look for amount: "Tk 1,234.56" or "Tk1234.56"
        val amountPattern = Pattern.compile("Tk\\s*?([\\d,]+(?:\\.\\d{2})?)", Pattern.CASE_INSENSITIVE)
        val amountMatcher = amountPattern.matcher(body)
        val amount = if (amountMatcher.find()) cleanDouble(amountMatcher.group(1)) else 0.0

        val fee = extractFee(body)

        // Look for Balance: "Balance Tk 1,234.56" or "Balance: 1,234.56"
        val balancePattern = Pattern.compile("(?:Balance|A/C Balance)\\s*(?:Tk|:)?\\s*?([\\d,.]+)", Pattern.CASE_INSENSITIVE)
        val balanceMatcher = balancePattern.matcher(body)
        val balance = if (balanceMatcher.find()) cleanDouble(balanceMatcher.group(1)) else 0.0

        // Look for TrxID: "TrxID BK999" or "TxnId: 8999" or "Txnld:"
        val trxPattern = Pattern.compile("(?:TrxID|TxnID|TxnId|Txnld|Txn ID):?\\s*([a-zA-Z0-9]+)", Pattern.CASE_INSENSITIVE)
        val trxMatcher = trxPattern.matcher(body)
        val trxId = if (trxMatcher.find()) trxMatcher.group(1) else null

        val isDebit = body.contains("sent", ignoreCase = true) || body.contains("Payment", ignoreCase = true)
        val direction = if (isDebit) TransactionDirection.DEBIT else TransactionDirection.CREDIT

        return ParsedTransaction(
            provider = provider,
            subType = TransactionType.UNKNOWN,
            direction = direction,
            amount = amount,
            fee = fee,
            balanceAfter = balance,
            trxId = trxId,
            counterpartyPhone = null,
            merchantName = null,
            smsTimestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date(timestamp)),
            rawMessage = body,
            isFallback = true
        )
    }

    private fun extractFee(body: String): Double {
        val matcher = OPTIONAL_FEE_PATTERN.matcher(body)
        return if (matcher.find()) cleanDouble(matcher.group(1)) else 0.0
    }

    private fun cleanDouble(str: String?): Double {
        if (str == null) return 0.0
        return try {
            str.replace(",", "").trim().trimEnd('.', ' ', ',').toDouble()
        } catch (e: Exception) {
            0.0
        }
    }
}
