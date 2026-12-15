package com.example

import com.example.domain.model.Provider
import com.example.domain.model.TransactionDirection
import com.example.domain.model.TransactionType
import com.example.domain.parser.SmsParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class SmsParserTest {

    @Test
    fun `test fixture 1 - bKash Cash In`() {
        val sms = "Cash In Tk 2,500.00 from 01712345678 successful. Fee Tk 0.00. Balance Tk 5,850.50. TrxID BK92837482 at 24/09/2026 14:30"
        val result = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.CASH_IN, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals(2500.00, result.amount, 0.001)
        assertEquals("BK92837482", result.trxId)
        assertEquals("01712345678", result.counterpartyPhone)
        assertEquals(5850.50, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 2 - bKash Send Money`() {
        val sms = "You have sent Tk 1,200.00 to 01812345678. Fee Tk 5.00. Balance Tk 4,645.50. TrxID BK92837483 at 24/09/2026 14:35"
        val result = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.SEND_MONEY, result.subType)
        assertEquals(TransactionDirection.DEBIT, result.direction)
        assertEquals(1200.00, result.amount, 0.001)
        assertEquals("BK92837483", result.trxId)
        assertEquals("01812345678", result.counterpartyPhone)
        assertEquals(4645.50, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 3 - bKash Receive Money`() {
        val sms = "You received Tk 3,000.00 from 01912345678. Balance Tk 7,645.50. TrxID BK92837484 at 24/09/2026 14:40"
        val result = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.RECEIVE_MONEY, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals(3000.00, result.amount, 0.001)
        assertEquals("BK92837484", result.trxId)
        assertEquals("01912345678", result.counterpartyPhone)
        assertEquals(7645.50, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 4 - bKash Payment`() {
        val sms = "Payment Tk 450.00 to SuperShop Mart. Balance Tk 7,195.50. TrxID BK92837485 at 24/09/2026 14:45"
        val result = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.PAYMENT, result.subType)
        assertEquals(TransactionDirection.DEBIT, result.direction)
        assertEquals(450.00, result.amount, 0.001)
        assertEquals("BK92837485", result.trxId)
        assertEquals("SuperShop Mart", result.merchantName)
        assertEquals(7195.50, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 5 - bKash Uddokta Cash-In`() {
        val sms = "Amount: Tk 5,000.00 Uddokta: 01799887766 TxnID: BK92837486 Balance: 12,195.50 24/09/2026 14:50"
        val result = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.UDDOKTA_CASH_IN, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals(5000.00, result.amount, 0.001)
        assertEquals("BK92837486", result.trxId)
        assertEquals("01799887766", result.counterpartyPhone)
        assertEquals(12195.50, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 6 - Nagad Cash In`() {
        val sms = "Cash-In from A/C: ***4567 Tk 1,500.00 Fee: Tk 0.00, Your A/C Balance: Tk 3,450.00. TxnId: 78NAGAD1 Date: 24-Sep-2026 02:55 pm"
        val result = SmsParser.parse("Nagad", sms)

        assertEquals(Provider.NAGAD, result.provider)
        assertEquals(TransactionType.CASH_IN, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals(1500.00, result.amount, 0.001)
        assertEquals("78NAGAD1", result.trxId)
        assertEquals("4567", result.counterpartyPhone)
        assertEquals(3450.00, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 7 - Nagad Send Money`() {
        val sms = "You have sent Tk 800.00 to 01611223344. Fee Tk 4.00. Balance Tk 2,646.00. TxnID: 78NAGAD2 Date: 24-Sep-2026 03:00 PM"
        val result = SmsParser.parse("Nagad", sms)

        assertEquals(Provider.NAGAD, result.provider)
        assertEquals(TransactionType.SEND_MONEY, result.subType)
        assertEquals(TransactionDirection.DEBIT, result.direction)
        assertEquals(800.00, result.amount, 0.001)
        assertEquals("78NAGAD2", result.trxId)
        assertEquals("01611223344", result.counterpartyPhone)
        assertEquals(2646.00, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 8 - Nagad Receive Money`() {
        val sms = "You have received Tk 2,200.00 from 01511223344. Balance Tk 4,846.00. TxnId: 78NAGAD3 Date: 24-Sep-2026 03:05 PM"
        val result = SmsParser.parse("Nagad", sms)

        assertEquals(Provider.NAGAD, result.provider)
        assertEquals(TransactionType.RECEIVE_MONEY, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals(2200.00, result.amount, 0.001)
        assertEquals("78NAGAD3", result.trxId)
        assertEquals("01511223344", result.counterpartyPhone)
        assertEquals(4846.00, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 9 - Rocket Cash In`() {
        val sms = "You have received Tk 4,000.00 from 01700112233. Your balance is Tk 9,200.00. Txn ID: RCK987654 at 24/09/2026 15:10"
        val result = SmsParser.parse("Rocket", sms)

        assertEquals(Provider.ROCKET, result.provider)
        assertEquals(TransactionType.CASH_IN, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals(4000.00, result.amount, 0.001)
        assertEquals("RCK987654", result.trxId)
        assertEquals("01700112233", result.counterpartyPhone)
        assertEquals(9200.00, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 10 - Rocket Payment`() {
        val sms = "Payment Tk 650.00 to Biller: Desh Electric. Balance Tk 8,550.00. Txn ID: RCK987655 at 24/09/2026 15:15"
        val result = SmsParser.parse("DBBL", sms)

        assertEquals(Provider.ROCKET, result.provider)
        assertEquals(TransactionType.PAYMENT, result.subType)
        assertEquals(TransactionDirection.DEBIT, result.direction)
        assertEquals(650.00, result.amount, 0.001)
        assertEquals("RCK987655", result.trxId)
        assertEquals("Desh Electric", result.merchantName)
        assertEquals(8550.00, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 11 - bKash Uddokta alternate spacing`() {
        val sms = "Amount: Tk 10,000.00 Uddokta: 01600000000 TxnID: BK998877 Balance: 22,195.50 24/09/2026 15:20"
        val result = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.UDDOKTA_CASH_IN, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals(10000.00, result.amount, 0.001)
        assertEquals("BK998877", result.trxId)
        assertEquals("01600000000", result.counterpartyPhone)
        assertEquals(22195.50, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fixture 12 - Nagad Cash In with Txnld typo variation`() {
        val sms = "Cash-In from A/C: *******8901 Tk 500.00 Fee: Tk 0.00, Your A/C Balance: Tk 5,346.00. Txnld: 78NAGAD4 Date: 24-Sep-2026 03:25 pm"
        val result = SmsParser.parse("Nagad", sms)

        assertEquals(Provider.NAGAD, result.provider)
        assertEquals(TransactionType.CASH_IN, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals(500.00, result.amount, 0.001)
        assertEquals("78NAGAD4", result.trxId)
        assertEquals("8901", result.counterpartyPhone)
        assertEquals(5346.00, result.balanceAfter, 0.001)
    }

    @Test
    fun `test fallback for unknown message format`() {
        val sms = "Received Tk 1,500.00 for order from 0188888888. New balance is 9,999.00."
        val result = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.UNKNOWN, result.subType)
        assertEquals(1500.00, result.amount, 0.001)
    }

    @Test
    fun `test bKash mobile recharge and balance continuity`() {
        val sms = "Mobile Recharge of Tk 50.00 to 01712345678 successful. Fee Tk 0.00. Balance Tk 450.00. TrxID RCH12345 at 15/12/2026 10:30."
        val parsed = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, parsed.provider)
        assertEquals(TransactionType.MOBILE_RECHARGE, parsed.subType)
        assertEquals(TransactionDirection.DEBIT, parsed.direction)
        assertEquals(50.00, parsed.amount, 0.001)
        assertEquals(450.00, parsed.balanceAfter, 0.001)
        assertEquals("RCH12345", parsed.trxId)

        val check = com.example.domain.security.BalanceSecurityVerifier.verify(
            parsed = parsed,
            previousBalance = 500.00,
            isCheckEnabled = true
        )
        assertEquals(com.example.domain.security.BalanceCheckResult.Valid, check)
    }

    @Test
    fun `test bKash received mobile recharge request is parsed as DEBIT`() {
        val sms = "Received Mobile Recharge request of Tk 100.00 for 01712345678. Balance Tk 400.00. TrxID RCH9988 at 15/12/2026 10:35."
        val parsed = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, parsed.provider)
        assertEquals(TransactionType.MOBILE_RECHARGE, parsed.subType)
        assertEquals(TransactionDirection.DEBIT, parsed.direction)
        assertEquals(100.00, parsed.amount, 0.001)
        assertEquals(400.00, parsed.balanceAfter, 0.001)
    }

    @Test
    fun `test bKash cash out with fee and balance continuity`() {
        val sms = "Cash Out Tk 1,000.00 to 01812345678 successful. Fee Tk 18.50. Balance Tk 3,981.50. TrxID CSH12345 at 15/12/2026 11:00."
        val parsed = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, parsed.provider)
        assertEquals(TransactionType.CASH_OUT, parsed.subType)
        assertEquals(TransactionDirection.DEBIT, parsed.direction)
        assertEquals(1000.00, parsed.amount, 0.001)
        assertEquals(18.50, parsed.fee, 0.001)
        assertEquals(3981.50, parsed.balanceAfter, 0.001)

        val check = com.example.domain.security.BalanceSecurityVerifier.verify(
            parsed = parsed,
            previousBalance = 5000.00,
            isCheckEnabled = true
        )
        assertEquals(com.example.domain.security.BalanceCheckResult.Valid, check)
    }

    @Test
    fun `test bKash cashback is parsed as CREDIT`() {
        val sms = "You have received Cashback of Tk 10.00. Balance Tk 510.00. TrxID CB123 at 15/12/2026 12:05."
        val parsed = SmsParser.parse("bKash", sms)

        assertEquals(Provider.BKASH, parsed.provider)
        assertEquals(TransactionType.CASHBACK, parsed.subType)
        assertEquals(TransactionDirection.CREDIT, parsed.direction)
        assertEquals(10.00, parsed.amount, 0.001)
        assertEquals(510.00, parsed.balanceAfter, 0.001)
    }

    @Test
    fun `test nagad mobile recharge and cash out`() {
        val rechargeSms = "Mobile Recharge of Tk 50.00 to 01712345678 is successful. Fee: Tk 0.00, Your A/C Balance: Tk 450.00. TxnID: NGD12345 Date: 15-DEC-26 10:30 AM."
        val recharge = SmsParser.parse("Nagad", rechargeSms)
        assertEquals(Provider.NAGAD, recharge.provider)
        assertEquals(TransactionType.MOBILE_RECHARGE, recharge.subType)
        assertEquals(TransactionDirection.DEBIT, recharge.direction)
        assertEquals(450.00, recharge.balanceAfter, 0.001)

        val cashOutSms = "Cash-Out to A/C: ***899 Tk 1,000.00 Fee: Tk 12.50, Your A/C Balance: Tk 2,000.00. TxnID: 5387510759 Date: 15-DEC-26 10:30 am."
        val cashOut = SmsParser.parse("Nagad", cashOutSms)
        assertEquals(Provider.NAGAD, cashOut.provider)
        assertEquals(TransactionType.CASH_OUT, cashOut.subType)
        assertEquals(TransactionDirection.DEBIT, cashOut.direction)
        assertEquals(1000.00, cashOut.amount, 0.001)
        assertEquals(12.50, cashOut.fee, 0.001)
        assertEquals(2000.00, cashOut.balanceAfter, 0.001)
    }

    @Test
    fun `test rocket top-up and cash out`() {
        val topUpSms = "Top-up Tk 50.00 to 01712345678. Your balance is Tk 450.00. Txn ID: RCK12345 at 15/12/2026 10:30."
        val topUp = SmsParser.parse("16216", topUpSms)
        assertEquals(Provider.ROCKET, topUp.provider)
        assertEquals(TransactionType.MOBILE_RECHARGE, topUp.subType)
        assertEquals(TransactionDirection.DEBIT, topUp.direction)
        assertEquals(50.00, topUp.amount, 0.001)
        assertEquals(450.00, topUp.balanceAfter, 0.001)

        val cashOutSms = "Cash-Out Tk 1,000.00 to 01812345678. Fee Tk 18.00. Your balance is Tk 2,000.00. Txn ID: RCK555 at 15/12/2026 11:00."
        val cashOut = SmsParser.parse("Rocket", cashOutSms)
        assertEquals(Provider.ROCKET, cashOut.provider)
        assertEquals(TransactionType.CASH_OUT, cashOut.subType)
        assertEquals(TransactionDirection.DEBIT, cashOut.direction)
        assertEquals(18.00, cashOut.fee, 0.001)
        assertEquals(2000.00, cashOut.balanceAfter, 0.001)
    }

    @Test
    fun `test fallback treats unknown recharge wording as DEBIT`() {
        val sms = "Airtel recharge Tk 49 succeeded. Balance Tk 451.00."
        val parsed = SmsParser.parse("bKash", sms)
        assertEquals(Provider.BKASH, parsed.provider)
        assertEquals(TransactionDirection.DEBIT, parsed.direction)
        assertEquals(49.00, parsed.amount, 0.001)
        assertEquals(451.00, parsed.balanceAfter, 0.001)
    }

    @Test
    fun `test upay cash in, receive money, mobile recharge and cash out`() {
        val cashInSms = "You have received Cash-In of Tk 1,000.00 from 01812345678. Balance: Tk 1,500.00. TrxID: UPY12345 at 15/12/2026 10:30."
        val cashIn = SmsParser.parse("Upay", cashInSms)
        assertEquals(Provider.UPAY, cashIn.provider)
        assertEquals(TransactionType.CASH_IN, cashIn.subType)
        assertEquals(TransactionDirection.CREDIT, cashIn.direction)
        assertEquals(1000.00, cashIn.amount, 0.001)
        assertEquals(1500.00, cashIn.balanceAfter, 0.001)
        assertEquals("UPY12345", cashIn.trxId)

        val rechargeSms = "Mobile Recharge of Tk 50.00 to 01712345678 successful. Fee: Tk 0.00. Balance: Tk 1,450.00. TrxID: UPY56789 at 15/12/2026 10:40."
        val recharge = SmsParser.parse("16268", rechargeSms)
        assertEquals(Provider.UPAY, recharge.provider)
        assertEquals(TransactionType.MOBILE_RECHARGE, recharge.subType)
        assertEquals(TransactionDirection.DEBIT, recharge.direction)
        assertEquals(50.00, recharge.amount, 0.001)
        assertEquals(1450.00, recharge.balanceAfter, 0.001)

        val check = com.example.domain.security.BalanceSecurityVerifier.verify(
            parsed = recharge,
            previousBalance = 1500.00,
            isCheckEnabled = true
        )
        assertEquals(com.example.domain.security.BalanceCheckResult.Valid, check)

        val cashOutSms = "Cash-Out of Tk 500.00 to 01812345678. Fee: Tk 7.00. Balance: Tk 943.00. TrxID: UPY99999 at 15/12/2026 11:00."
        val cashOut = SmsParser.parse("Upay", cashOutSms)
        assertEquals(Provider.UPAY, cashOut.provider)
        assertEquals(TransactionType.CASH_OUT, cashOut.subType)
        assertEquals(TransactionDirection.DEBIT, cashOut.direction)
        assertEquals(7.00, cashOut.fee, 0.001)
        assertEquals(943.00, cashOut.balanceAfter, 0.001)
    }
}
