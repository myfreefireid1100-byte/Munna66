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
        "(?:Cash\\s*In\\s*Received\\.\\s*)?Amount:\\s*Tk\\s*?([\\d,]+(?:\\.\\d{1,2})?)\\s+Uddokta:\\s*(\\d+)\\s+(?:TxnID|TrxID|TxnId|Txnld):?\\s*(\\w+)\\s+Balance:\\s*(?:Tk\\s*)?([\\d,.]+)\\s+([\\d/]+ [\\d:]+)",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Cash In
    // e.g. Cash In Tk 500.00 from 01835382899 successful. Fee Tk 0.00. Balance Tk 504.82. TrxID BLR0EPTJ80 at 27/12/2024 17:31.
    private val BKASH_CASH_IN_PATTERN = Pattern.compile(
        "Cash In Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+from\\s+(\\d+)\\s+successful\\..*?Balance Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Cash Out (Customer debit)
    // e.g. Cash Out Tk 1,000.00 to 01812345678 successful. Fee Tk 18.50. Balance Tk 3,981.50. TrxID CSH123 at 15/12/2026 11:00.
    private val BKASH_CASH_OUT_PATTERN = Pattern.compile(
        "Cash\\s*-?Out(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+(\\d+)\\s*(?:is\\s+)?(?:successful)?\\.?.*?Balance\\s*(?:Tk|:)?\\s*([\\d,]+(?:\\.\\d{1,2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+at\\s+([\\d/: .apmAPM]+))?",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Mobile Recharge (Customer debit)
    // e.g. Mobile Recharge of Tk 50.00 to 01712345678 successful. Fee Tk 0.00. Balance Tk 450.00. TrxID ABC123 at 15/12/2026 10:30.
    // or: Received Mobile Recharge request of Tk 50.00 for 01712345678. Balance Tk 450.00. TrxID ABC123 at 15/12/2026 10:30.
    private val BKASH_MOBILE_RECHARGE_PATTERN = Pattern.compile(
        "(?:Received\\s+)?Mobile Recharge(?:\\s+request)?(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+(?:to|for)\\s+(\\d+)\\s*(?:is\\s+)?(?:successful)?\\.?.*?Balance\\s*(?:Tk|:)?\\s*([\\d,]+(?:\\.\\d{1,2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+at\\s+([\\d/: .apmAPM]+))?",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Send Money
    // e.g. You have sent Tk 300.00 to 01765432109. Charge Tk 5.00. Balance Tk 1248.50. TrxID SND7PLQ29 at 04/03/2025 09:12.
    private val BKASH_SEND_MONEY_PATTERN = Pattern.compile(
        "You have sent Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+(\\d+)\\..*?Balance Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Receive Money
    // e.g. You received Tk 1500.00 from 01928374655. Balance Tk 2050.00. TrxID RCV98QPL0 at 11/05/2025 08:41.
    private val BKASH_RECEIVE_MONEY_PATTERN = Pattern.compile(
        "You received Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+from\\s+(\\d+)\\..*?Balance Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Payment
    // e.g. Payment Tk 650.00 to Daraz. Balance Tk 1299.00. TrxID PMT91KDW2 at 18/02/2025 14:21.
    private val BKASH_PAYMENT_PATTERN = Pattern.compile(
        "Payment(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+([^.]+?)\\.(?:\\s*(?:is\\s+)?successful\\.)?.*?Balance\\s*(?:Tk|:)?\\s*([\\d,]+(?:\\.\\d{1,2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+at\\s+([\\d/: .apmAPM]+))?",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Pay Bill
    // e.g. Pay Bill Tk 500.00 to DESCO successful. Fee Tk 0.00. Balance Tk 1,200.00. TrxID BIL123 at 15/12/2026 12:00.
    private val BKASH_PAY_BILL_PATTERN = Pattern.compile(
        "(?:Pay Bill|Bill Payment)(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+([^.]+?)\\s*(?:successful)?\\.?.*?Balance\\s*(?:Tk|:)?\\s*([\\d,]+(?:\\.\\d{1,2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+at\\s+([\\d/: .apmAPM]+))?",
        Pattern.CASE_INSENSITIVE
    )

    // bKash Cashback
    // e.g. You have received Cashback of Tk 10.00. Balance Tk 510.00. TrxID CB123 at 15/12/2026 12:05.
    private val BKASH_CASHBACK_PATTERN = Pattern.compile(
        "(?:You have received\\s+)?Cashback(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\.?.*?Balance\\s*(?:Tk|:)?\\s*([\\d,]+(?:\\.\\d{1,2})?)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+at\\s+([\\d/: .apmAPM]+))?",
        Pattern.CASE_INSENSITIVE
    )

    // Nagad Cash In
    // e.g. Cash-In from A/C: ***538 Tk4,550.00 Fee: Tk40.95, Your A/C Balance: Tk4,511.78. Txnld: 5387510759 Date: 11-MAY-25 07:49:46 am.
    private val NAGAD_CASH_IN_PATTERN = Pattern.compile(
        "Cash-In from A/C:\\s*\\*+(\\d+)\\s+Tk\\s*?([\\d,]+(?:\\.\\d{1,2})?)\\s+(?:Fee|Charge):\\s*Tk\\s*?([\\d.]+),?\\s*Your A/C Balance:\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn[LlI]d:?\\s*(\\w+)\\s+Date:\\s*([\\d\\-A-Za-z: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Nagad Cash-Out (A/C or phone format)
    // e.g. Cash-Out to A/C: ***899 Tk 1,000.00 Fee: Tk 12.50, Your A/C Balance: Tk 2,000.00. TxnID: 5387510759 Date: 15-DEC-26 10:30 am.
    private val NAGAD_CASH_OUT_AC_PATTERN = Pattern.compile(
        "Cash-?Out\\s+to\\s+A/C:\\s*\\*+(\\d+)\\s+Tk\\s*?([\\d,]+(?:\\.\\d{1,2})?)\\s+(?:Fee|Charge):\\s*Tk\\s*?([\\d.]+),?\\s*(?:Your A/C )?Balance:\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn[LlI]d:?\\s*(\\w+)\\s+Date:\\s*([\\d\\-A-Za-z: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    private val NAGAD_CASH_OUT_PHONE_PATTERN = Pattern.compile(
        "Cash-?Out(?:\\s+of)?\\s+Tk\\s*?([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+(\\d+)\\.?.*?Balance\\s*(?:Tk|:)?\\s*?([\\d,.]+)\\.\\s*Txn[LlI]d:?\\s*(\\w+)\\s+Date:\\s*([\\d\\-A-Za-z: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Nagad Mobile Recharge / Top-Up
    // e.g. Mobile Recharge of Tk 50.00 to 01712345678 is successful. Fee: Tk 0.00, Your A/C Balance: Tk 450.00. TxnID: NGD123 Date: 15-DEC-26 10:30 AM.
    private val NAGAD_MOBILE_RECHARGE_PATTERN = Pattern.compile(
        "(?:Mobile Recharge|Top-?Up)(?:\\s+of)?\\s+Tk\\s*?([\\d,]+(?:\\.\\d{1,2})?)\\s+(?:to|for)\\s+(\\d+).*?(?:Your A/C )?Balance:?\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn[LlI]d:?\\s*(\\w+)\\s+Date:\\s*([\\d\\-A-Za-z: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Nagad Send Money
    // e.g. You have sent Tk 850.00 to 01823456789. Fee Tk 5.00. Balance Tk 3200.40. TxnID: NGD72PLQ9 Date: 22-APR-25 12:19 PM.
    private val NAGAD_SEND_MONEY_PATTERN = Pattern.compile(
        "You have sent Tk\\s*?([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+(\\d+)\\..*?Balance\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn[LlI]d:?\\s*(\\w+)\\s+Date:\\s*([\\d\\-A-Za-z: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Nagad Receive Money
    // e.g. You have received Tk 1200.00 from 01755667788. Balance Tk 3500.20. TxnId: NGD552KF0 Date: 10-MAR-25 09:11 PM.
    private val NAGAD_RECEIVE_MONEY_PATTERN = Pattern.compile(
        "You have received Tk\\s*?([\\d,]+(?:\\.\\d{1,2})?)\\s+from\\s+(\\d+)\\..*?Balance\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn[LlI]d:?\\s*(\\w+)\\s+Date:\\s*([\\d\\-A-Za-z: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Nagad Payment / Bill Payment
    private val NAGAD_PAYMENT_PATTERN = Pattern.compile(
        "(?:Payment|Bill Payment|Pay Bill)(?:\\s+of)?\\s+Tk\\s*?([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+([^.]+?)\\s*(?:is\\s+successful)?\\.?.*?(?:Your A/C )?Balance:?\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn[LlI]d:?\\s*(\\w+)\\s+Date:\\s*([\\d\\-A-Za-z: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Rocket Cash In
    // e.g. You have received Tk 900.00 from 01987654321. Your balance is Tk 1750.50. Txn ID: RCK72LQ90 at 25/05/2025 11:17.
    private val ROCKET_CASH_IN_PATTERN = Pattern.compile(
        "You have received Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+from\\s+(\\d+)\\.\\s*Your balance is\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn ID:\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Rocket Send Money
    private val ROCKET_SEND_MONEY_PATTERN = Pattern.compile(
        "You have sent Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+(\\d+)\\..*?(?:Your balance is|Balance)\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn ID:\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Rocket Mobile Recharge / Top-up
    // e.g. Top-up Tk 50.00 to 01712345678. Your balance is Tk 450.00. Txn ID: RCK12345 at 15/12/2026 10:30.
    private val ROCKET_MOBILE_RECHARGE_PATTERN = Pattern.compile(
        "(?:Top-?up|Mobile Recharge)(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+(?:to|for)\\s+(\\d+)\\.?.*?(?:Your balance is|Balance)\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn ID:\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Rocket Cash-Out
    private val ROCKET_CASH_OUT_PATTERN = Pattern.compile(
        "Cash-?Out(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+(\\d+)\\.?.*?(?:Your balance is|Balance)\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn ID:\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Rocket Payment
    // e.g. Payment Tk 300.00 to Biller: GP. Balance Tk 940.75. Txn ID: DBBL91PWQ0 at 14/04/2025 10:29.
    private val ROCKET_PAYMENT_PATTERN = Pattern.compile(
        "Payment Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+to Biller:\\s*([^.]+)\\.\\s*(?:Your balance is|Balance)\\s*Tk\\s*?([\\d,.]+)\\.\\s*Txn ID:\\s*(\\w+)\\s+at\\s+([\\d/: .apmAPM]+)",
        Pattern.CASE_INSENSITIVE
    )

    // Upay patterns
    private val UPAY_CASH_IN_PATTERN = Pattern.compile(
        "(?:You have received\\s+)?Cash-?In(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+from\\s+(\\d+)\\.?.*?Balance:?\\s*Tk\\s*?([\\d,.]+)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+(?:at|Date:)\\s*([\\d/\\-A-Za-z: .apmAPM]+))?",
        Pattern.CASE_INSENSITIVE
    )

    private val UPAY_RECEIVE_MONEY_PATTERN = Pattern.compile(
        "You (?:have )?received(?:\\s+Money)?(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+from\\s+(\\d+)\\.?.*?Balance:?\\s*Tk\\s*?([\\d,.]+)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+(?:at|Date:)\\s*([\\d/\\-A-Za-z: .apmAPM]+))?",
        Pattern.CASE_INSENSITIVE
    )

    private val UPAY_MOBILE_RECHARGE_PATTERN = Pattern.compile(
        "(?:Mobile Recharge|Top-?Up)(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+(?:to|for)\\s+(\\d+)\\.?.*?Balance:?\\s*Tk\\s*?([\\d,.]+)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+(?:at|Date:)\\s*([\\d/\\-A-Za-z: .apmAPM]+))?",
        Pattern.CASE_INSENSITIVE
    )

    private val UPAY_CASH_OUT_PATTERN = Pattern.compile(
        "Cash-?Out(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+(\\d+)\\.?.*?Balance:?\\s*Tk\\s*?([\\d,.]+)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+(?:at|Date:)\\s*([\\d/\\-A-Za-z: .apmAPM]+))?",
        Pattern.CASE_INSENSITIVE
    )

    private val UPAY_SEND_MONEY_PATTERN = Pattern.compile(
        "You have sent(?:\\s+Tk)?\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+(\\d+)\\.?.*?Balance:?\\s*Tk\\s*?([\\d,.]+)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+(?:at|Date:)\\s*([\\d/\\-A-Za-z: .apmAPM]+))?",
        Pattern.CASE_INSENSITIVE
    )

    private val UPAY_PAYMENT_PATTERN = Pattern.compile(
        "(?:Payment|Pay Bill|Bill Payment)(?:\\s+of)?\\s+Tk\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s+to\\s+([^.]+?)\\s*(?:is\\s+successful|successful)?\\.?.*?Balance:?\\s*Tk\\s*?([\\d,.]+)\\.\\s*(?:TrxID|TxnID|TxnId):?\\s*(\\w+)(?:\\s+(?:at|Date:)\\s*([\\d/\\-A-Za-z: .apmAPM]+))?",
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
            s.contains("Rocket", ignoreCase = true) || s.contains("DBBL", ignoreCase = true) || s == "16216" || body.contains("Rocket", ignoreCase = true) -> Provider.ROCKET
            s.contains("Upay", ignoreCase = true) || s == "16268" || body.contains("Upay", ignoreCase = true) -> Provider.UPAY
            else -> Provider.UNKNOWN
        }

        val parsed = when (provider) {
            Provider.BKASH -> parseBkash(body)
            Provider.NAGAD -> parseNagad(body)
            Provider.ROCKET -> parseRocket(body)
            Provider.UPAY -> parseUpay(body)
            Provider.UNKNOWN -> {
                parseBkash(body) ?: parseNagad(body) ?: parseRocket(body) ?: parseUpay(body)
            }
        }

        if (parsed != null) {
            return parsed
        }

        return parseFallback(provider, body, defaultTimestamp)
    }

    private fun parseBkash(body: String): ParsedTransaction? {
        // Priority 1: Uddokta Cash-In
        if (body.contains("Uddokta:", ignoreCase = true)) {
            val matcher = BKASH_UDDOKTA_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.UDDOKTA_CASH_IN,
                    direction = TransactionDirection.CREDIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = 0.0,
                    balanceAfter = cleanDouble(matcher.group(4)),
                    trxId = matcher.group(3),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 2: Mobile Recharge (must check BEFORE "You received" since some recharge SMS begin with "Received Mobile Recharge request")
        if (body.contains("Mobile Recharge", ignoreCase = true)) {
            val matcher = BKASH_MOBILE_RECHARGE_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.MOBILE_RECHARGE,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 3: Cash In
        if (body.contains("Cash In", ignoreCase = true)) {
            val matcher = BKASH_CASH_IN_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.CASH_IN,
                    direction = TransactionDirection.CREDIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 4: Cash Out (DEBIT)
        if (body.contains("Cash Out", ignoreCase = true) || body.contains("Cash-Out", ignoreCase = true)) {
            val matcher = BKASH_CASH_OUT_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.CASH_OUT,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 5: Send Money (DEBIT)
        if (body.contains("You have sent", ignoreCase = true)) {
            val matcher = BKASH_SEND_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.SEND_MONEY,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 6: Cashback (CREDIT)
        if (body.contains("Cashback", ignoreCase = true)) {
            val matcher = BKASH_CASHBACK_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.CASHBACK,
                    direction = TransactionDirection.CREDIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = 0.0,
                    balanceAfter = cleanDouble(matcher.group(2)),
                    trxId = matcher.group(3),
                    counterpartyPhone = null,
                    merchantName = "bKash Cashback",
                    smsTimestamp = matcher.group(4)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 7: Receive Money (CREDIT)
        if (body.contains("You received", ignoreCase = true)) {
            val matcher = BKASH_RECEIVE_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.RECEIVE_MONEY,
                    direction = TransactionDirection.CREDIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 8: Pay Bill (DEBIT)
        if (body.contains("Pay Bill", ignoreCase = true) || body.contains("Bill Payment", ignoreCase = true)) {
            val matcher = BKASH_PAY_BILL_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.PAY_BILL,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = null,
                    merchantName = matcher.group(2)?.trim(),
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 9: Payment (DEBIT)
        if (body.contains("Payment", ignoreCase = true)) {
            val matcher = BKASH_PAYMENT_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.BKASH,
                    subType = TransactionType.PAYMENT,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = null,
                    merchantName = matcher.group(2)?.trim(),
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        return null
    }

    private fun parseNagad(body: String): ParsedTransaction? {
        // Priority 1: Cash In (CREDIT)
        if (body.contains("Cash-In", ignoreCase = true) || body.contains("Cash In", ignoreCase = true)) {
            val matcher = NAGAD_CASH_IN_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.NAGAD,
                    subType = TransactionType.CASH_IN,
                    direction = TransactionDirection.CREDIT,
                    amount = cleanDouble(matcher.group(2)),
                    fee = cleanDouble(matcher.group(3)),
                    balanceAfter = cleanDouble(matcher.group(4)),
                    trxId = matcher.group(5),
                    counterpartyPhone = matcher.group(1),
                    merchantName = null,
                    smsTimestamp = matcher.group(6)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 2: Mobile Recharge / Top-Up (DEBIT)
        if (body.contains("Mobile Recharge", ignoreCase = true) || body.contains("Top-Up", ignoreCase = true) || body.contains("TopUp", ignoreCase = true)) {
            val matcher = NAGAD_MOBILE_RECHARGE_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.NAGAD,
                    subType = TransactionType.MOBILE_RECHARGE,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 3: Cash-Out (DEBIT)
        if (body.contains("Cash-Out", ignoreCase = true) || body.contains("Cash Out", ignoreCase = true)) {
            val acMatcher = NAGAD_CASH_OUT_AC_PATTERN.matcher(body)
            if (acMatcher.find()) {
                return ParsedTransaction(
                    provider = Provider.NAGAD,
                    subType = TransactionType.CASH_OUT,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(acMatcher.group(2)),
                    fee = cleanDouble(acMatcher.group(3)),
                    balanceAfter = cleanDouble(acMatcher.group(4)),
                    trxId = acMatcher.group(5),
                    counterpartyPhone = acMatcher.group(1),
                    merchantName = null,
                    smsTimestamp = acMatcher.group(6)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
            val phoneMatcher = NAGAD_CASH_OUT_PHONE_PATTERN.matcher(body)
            if (phoneMatcher.find()) {
                return ParsedTransaction(
                    provider = Provider.NAGAD,
                    subType = TransactionType.CASH_OUT,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(phoneMatcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(phoneMatcher.group(3)),
                    trxId = phoneMatcher.group(4),
                    counterpartyPhone = phoneMatcher.group(2),
                    merchantName = null,
                    smsTimestamp = phoneMatcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 4: Send Money (DEBIT)
        if (body.contains("You have sent", ignoreCase = true)) {
            val matcher = NAGAD_SEND_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.NAGAD,
                    subType = TransactionType.SEND_MONEY,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 5: Receive Money (CREDIT)
        if (body.contains("You have received", ignoreCase = true)) {
            val matcher = NAGAD_RECEIVE_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.NAGAD,
                    subType = TransactionType.RECEIVE_MONEY,
                    direction = TransactionDirection.CREDIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 6: Payment / Bill Payment (DEBIT)
        if (body.contains("Payment", ignoreCase = true) || body.contains("Pay Bill", ignoreCase = true)) {
            val matcher = NAGAD_PAYMENT_PATTERN.matcher(body)
            if (matcher.find()) {
                val isBill = body.contains("Bill", ignoreCase = true)
                return ParsedTransaction(
                    provider = Provider.NAGAD,
                    subType = if (isBill) TransactionType.PAY_BILL else TransactionType.PAYMENT,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = null,
                    merchantName = matcher.group(2)?.trim(),
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        return null
    }

    private fun parseRocket(body: String): ParsedTransaction? {
        // Priority 1: Cash In / Receive Money (CREDIT)
        if (body.contains("You have received", ignoreCase = true) || body.contains("received Tk", ignoreCase = true)) {
            val matcher = ROCKET_CASH_IN_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.ROCKET,
                    subType = TransactionType.CASH_IN,
                    direction = TransactionDirection.CREDIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 2: Mobile Recharge / Top-up (DEBIT)
        if (body.contains("Top-up", ignoreCase = true) || body.contains("Topup", ignoreCase = true) || body.contains("Mobile Recharge", ignoreCase = true)) {
            val matcher = ROCKET_MOBILE_RECHARGE_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.ROCKET,
                    subType = TransactionType.MOBILE_RECHARGE,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 3: Cash-Out (DEBIT)
        if (body.contains("Cash-Out", ignoreCase = true) || body.contains("Cash Out", ignoreCase = true)) {
            val matcher = ROCKET_CASH_OUT_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.ROCKET,
                    subType = TransactionType.CASH_OUT,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 4: Send Money (DEBIT)
        if (body.contains("You have sent", ignoreCase = true)) {
            val matcher = ROCKET_SEND_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.ROCKET,
                    subType = TransactionType.SEND_MONEY,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 5: Payment (DEBIT)
        if (body.contains("Payment", ignoreCase = true) && body.contains("Biller", ignoreCase = true)) {
            val matcher = ROCKET_PAYMENT_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.ROCKET,
                    subType = TransactionType.PAYMENT,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = null,
                    merchantName = matcher.group(2)?.trim(),
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        return null
    }

    private fun parseUpay(body: String): ParsedTransaction? {
        // Priority 1: Cash-In (CREDIT)
        if (body.contains("Cash-In", ignoreCase = true) || body.contains("Cash In", ignoreCase = true)) {
            val matcher = UPAY_CASH_IN_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.UPAY,
                    subType = TransactionType.CASH_IN,
                    direction = TransactionDirection.CREDIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 2: Mobile Recharge / Top-Up (DEBIT)
        if (body.contains("Mobile Recharge", ignoreCase = true) || body.contains("Top-Up", ignoreCase = true) || body.contains("Topup", ignoreCase = true)) {
            val matcher = UPAY_MOBILE_RECHARGE_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.UPAY,
                    subType = TransactionType.MOBILE_RECHARGE,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 3: Cash-Out (DEBIT)
        if (body.contains("Cash-Out", ignoreCase = true) || body.contains("Cash Out", ignoreCase = true)) {
            val matcher = UPAY_CASH_OUT_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.UPAY,
                    subType = TransactionType.CASH_OUT,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 4: Send Money (DEBIT)
        if (body.contains("You have sent", ignoreCase = true)) {
            val matcher = UPAY_SEND_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.UPAY,
                    subType = TransactionType.SEND_MONEY,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 5: Receive Money (CREDIT)
        if (body.contains("received", ignoreCase = true)) {
            val matcher = UPAY_RECEIVE_MONEY_PATTERN.matcher(body)
            if (matcher.find()) {
                return ParsedTransaction(
                    provider = Provider.UPAY,
                    subType = TransactionType.RECEIVE_MONEY,
                    direction = TransactionDirection.CREDIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = matcher.group(2),
                    merchantName = null,
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        // Priority 6: Payment / Bill Pay (DEBIT)
        if (body.contains("Payment", ignoreCase = true) || body.contains("Pay Bill", ignoreCase = true)) {
            val matcher = UPAY_PAYMENT_PATTERN.matcher(body)
            if (matcher.find()) {
                val isBill = body.contains("Bill", ignoreCase = true)
                return ParsedTransaction(
                    provider = Provider.UPAY,
                    subType = if (isBill) TransactionType.PAY_BILL else TransactionType.PAYMENT,
                    direction = TransactionDirection.DEBIT,
                    amount = cleanDouble(matcher.group(1)),
                    fee = extractFee(body),
                    balanceAfter = cleanDouble(matcher.group(3)),
                    trxId = matcher.group(4),
                    counterpartyPhone = null,
                    merchantName = matcher.group(2)?.trim(),
                    smsTimestamp = matcher.group(5)?.trim()?.removeSuffix(".") ?: "",
                    rawMessage = body
                )
            }
        }

        return null
    }

    private fun parseFallback(provider: Provider, body: String, timestamp: Long): ParsedTransaction {
        val amountPattern = Pattern.compile("Tk\\s*?([\\d,]+(?:\\.\\d{1,2})?)", Pattern.CASE_INSENSITIVE)
        val amountMatcher = amountPattern.matcher(body)
        val amount = if (amountMatcher.find()) cleanDouble(amountMatcher.group(1)) else 0.0

        val fee = extractFee(body)

        val balancePattern = Pattern.compile("(?:Your balance is|A/C Balance|Balance)\\s*(?:Tk|:)?\\s*?([\\d,.]+)", Pattern.CASE_INSENSITIVE)
        val balanceMatcher = balancePattern.matcher(body)
        val balance = if (balanceMatcher.find()) cleanDouble(balanceMatcher.group(1)) else 0.0

        val trxPattern = Pattern.compile("(?:TrxID|TxnID|TxnId|Txnld|Txn ID):?\\s*([a-zA-Z0-9]+)", Pattern.CASE_INSENSITIVE)
        val trxMatcher = trxPattern.matcher(body)
        val trxId = if (trxMatcher.find()) trxMatcher.group(1) else null

        val lower = body.lowercase()
        val isDebit = listOf(
            "mobile recharge",
            "recharge",
            "top-up",
            "topup",
            "top up",
            "cash out",
            "cash-out",
            "cashout",
            "you have sent",
            "send money",
            "sent tk",
            "payment",
            "pay bill",
            "bill pay",
            "withdrawn",
            "deducted",
            "purchase",
            "debit",
            "transfer to"
        ).any { lower.contains(it) }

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
