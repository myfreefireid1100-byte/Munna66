package com.example

import com.example.domain.model.Provider
import com.example.domain.model.TransactionDirection
import com.example.domain.model.TransactionType
import com.example.domain.parser.SmsParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun test_1_bkash_cash_in() {
        val sms = "Cash In Tk 500.00 from 01835382899 successful. Fee Tk 0.00. Balance Tk 504.82. TrxID BLR0EPTJ80 at 27/12/2024 17:31."
        val result = SmsParser.parse("bKash", sms)
        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.CASH_IN, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals("01835382899", result.counterpartyPhone)
        assertEquals(500.00, result.amount, 0.001)
        assertEquals("BLR0EPTJ80", result.trxId)
        assertEquals(0.00, result.fee, 0.001)
        assertEquals(504.82, result.balanceAfter, 0.001)
    }

    @Test
    fun test_2_bkash_send_money() {
        val sms = "You have sent Tk 300.00 to 01765432109. Charge Tk 5.00. Balance Tk 1248.50. TrxID SND7PLQ29 at 04/03/2025 09:12."
        val result = SmsParser.parse("bKash", sms)
        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.SEND_MONEY, result.subType)
        assertEquals(TransactionDirection.DEBIT, result.direction)
        assertEquals("01765432109", result.counterpartyPhone)
        assertEquals(300.00, result.amount, 0.001)
        assertEquals("SND7PLQ29", result.trxId)
        assertEquals(5.00, result.fee, 0.001)
        assertEquals(1248.50, result.balanceAfter, 0.001)
    }

    @Test
    fun test_3_bkash_receive_money() {
        val sms = "You received Tk 1500.00 from 01928374655. Balance Tk 2050.00. TrxID RCV98QPL0 at 11/05/2025 08:41."
        val result = SmsParser.parse("bKash", sms)
        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.RECEIVE_MONEY, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals("01928374655", result.counterpartyPhone)
        assertEquals(1500.00, result.amount, 0.001)
        assertEquals("RCV98QPL0", result.trxId)
        assertEquals(2050.00, result.balanceAfter, 0.001)
    }

    @Test
    fun test_4_bkash_payment() {
        val sms = "Payment Tk 650.00 to Daraz. Balance Tk 1299.00. TrxID PMT91KDW2 at 18/02/2025 14:21."
        val result = SmsParser.parse("bKash", sms)
        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.PAYMENT, result.subType)
        assertEquals(TransactionDirection.DEBIT, result.direction)
        assertEquals("Daraz", result.merchantName)
        assertEquals(650.00, result.amount, 0.001)
        assertEquals("PMT91KDW2", result.trxId)
        assertEquals(1299.00, result.balanceAfter, 0.001)
    }

    @Test
    fun test_5_bkash_uddokta_cash_in() {
        val sms = "Cash In Received. Amount: Tk 2000.00 Uddokta: 01327109651 TxnID: 747DF0AU Balance: 2017.02 29/07/2025 19:31"
        val result = SmsParser.parse("bKash", sms)
        assertEquals(Provider.BKASH, result.provider)
        assertEquals(TransactionType.UDDOKTA_CASH_IN, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals("01327109651", result.counterpartyPhone)
        assertEquals(2000.00, result.amount, 0.001)
        assertEquals("747DF0AU", result.trxId)
        assertEquals(2017.02, result.balanceAfter, 0.001)
    }

    @Test
    fun test_6_nagad_cash_in() {
        val sms = "Cash-In from A/C: ***538 Tk4,550.00 Fee: Tk40.95, Your A/C Balance: Tk4,511.78. Txnld: 5387510759 Date: 11-MAY-25 07:49:46 am."
        val result = SmsParser.parse("Nagad", sms)
        assertEquals(Provider.NAGAD, result.provider)
        assertEquals(TransactionType.CASH_IN, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals(4550.00, result.amount, 0.001)
        assertEquals("5387510759", result.trxId)
        assertEquals(40.95, result.fee, 0.001)
        assertEquals(4511.78, result.balanceAfter, 0.001)
    }

    @Test
    fun test_7_nagad_send_money() {
        val sms = "You have sent Tk 850.00 to 01823456789. Fee Tk 5.00. Balance Tk 3200.40. TxnID: NGD72PLQ9 Date: 22-APR-25 12:19 PM."
        val result = SmsParser.parse("Nagad", sms)
        assertEquals(Provider.NAGAD, result.provider)
        assertEquals(TransactionType.SEND_MONEY, result.subType)
        assertEquals(TransactionDirection.DEBIT, result.direction)
        assertEquals("01823456789", result.counterpartyPhone)
        assertEquals(850.00, result.amount, 0.001)
        assertEquals("NGD72PLQ9", result.trxId)
        assertEquals(5.00, result.fee, 0.001)
        assertEquals(3200.40, result.balanceAfter, 0.001)
    }

    @Test
    fun test_8_nagad_receive_money() {
        val sms = "You have received Tk 1200.00 from 01755667788. Balance Tk 3500.20. TxnId: NGD552KF0 Date: 10-MAR-25 09:11 PM."
        val result = SmsParser.parse("Nagad", sms)
        assertEquals(Provider.NAGAD, result.provider)
        assertEquals(TransactionType.RECEIVE_MONEY, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals("01755667788", result.counterpartyPhone)
        assertEquals(1200.00, result.amount, 0.001)
        assertEquals("NGD552KF0", result.trxId)
        assertEquals(3500.20, result.balanceAfter, 0.001)
    }

    @Test
    fun test_9_rocket_cash_in() {
        val sms = "You have received Tk 900.00 from 01987654321. Your balance is Tk 1750.50. Txn ID: RCK72LQ90 at 25/05/2025 11:17."
        val result = SmsParser.parse("Rocket", sms)
        assertEquals(Provider.ROCKET, result.provider)
        assertEquals(TransactionType.CASH_IN, result.subType)
        assertEquals(TransactionDirection.CREDIT, result.direction)
        assertEquals("01987654321", result.counterpartyPhone)
        assertEquals(900.00, result.amount, 0.001)
        assertEquals("RCK72LQ90", result.trxId)
        assertEquals(1750.50, result.balanceAfter, 0.001)
    }

    @Test
    fun test_10_rocket_payment() {
        val sms = "Payment Tk 300.00 to Biller: GP. Balance Tk 940.75. Txn ID: DBBL91PWQ0 at 14/04/2025 10:29."
        val result = SmsParser.parse("16216", sms)
        assertEquals(Provider.ROCKET, result.provider)
        assertEquals(TransactionType.PAYMENT, result.subType)
        assertEquals(TransactionDirection.DEBIT, result.direction)
        assertEquals("GP", result.merchantName)
        assertEquals(300.00, result.amount, 0.001)
        assertEquals("DBBL91PWQ0", result.trxId)
        assertEquals(940.75, result.balanceAfter, 0.001)
    }
}

