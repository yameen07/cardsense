package com.cardsense.smsparser

import com.cardsense.smsparser.models.Decision
import com.cardsense.smsparser.models.TransactionType
import com.cardsense.smsparser.parser.SmsParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsParserTest {

    @Test
    fun `clear credit card spend is included with high confidence`() {
        val sms = "INR 1,250.00 spent on HDFC Bank Credit Card xx5678 at SWIGGY on 03-04-2026. Avl Limit: INR 1,45,300.00."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.INCLUDE, result.decision)
        assertNull(result.excludeReason)
        assertNotNull(result.transaction)
        assertEquals(1250.0, result.transaction!!.amount, 0.01)
        assertEquals("INR", result.transaction.currency)
        assertEquals("HDFC Bank", result.transaction.bank)
        assertEquals("5678", result.transaction.cardLastFour)
        assertEquals("SWIGGY", result.transaction.merchant)
        assertEquals(TransactionType.DEBIT, result.transaction.type)
        assertEquals("2026-04-03", result.transaction.date)
        assertTrue(result.confidence >= 0.85)
    }

    @Test
    fun `debit card transaction is excluded`() {
        val sms = "Transaction Alert: Rs. 500.00 debited from your HDFC Bank Debit Card ending 1234 at SWIGGY on 06-04-26."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("DEBIT_CARD", result.excludeReason)
        assertNull(result.transaction)
        assertTrue(result.confidence >= 0.9)
    }

    @Test
    fun `OTP message is excluded`() {
        val sms = "Use 458219 as your OTP for HDFC Bank Net Banking login. Valid for 5 mins. Do NOT share with anyone."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("OTP", result.excludeReason)
        assertNull(result.transaction)
        assertTrue(result.confidence >= 0.95)
    }

    @Test
    fun `UPI savings account debit is excluded`() {
        val sms = "ICICI Bank Acct XX123 debited Rs 2,500.00 on 04-Apr-26 & credited to UPI/swiggy@hdfc/Payment. UPI Ref:240412345678. Call 18002662 if not you."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("UPI_BANK_ACCOUNT", result.excludeReason)
        assertNull(result.transaction)
        assertTrue(result.confidence >= 0.9)
    }

    @Test
    fun `fintech co-branded card resolves to issuer bank - Jupiter Federal`() {
        val sms = "Hey there, you've spent Rs 1836.00 to HOSPITALITY PVT DELHI IN on your Edge Federal Bank Credit Card ending 4422 on 07-04-2026. Tap to view your transactions in the Jupiter app."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.INCLUDE, result.decision)
        assertNotNull(result.transaction)
        assertEquals("Federal Bank", result.transaction!!.bank)
        assertEquals(1836.0, result.transaction.amount, 0.01)
        assertEquals("4422", result.transaction.cardLastFour)
    }

    @Test
    fun `fintech co-branded card resolves to issuer bank - BOBCARD`() {
        val sms = "You've spent Rs. 849.00 at Blackwater Coffee, Gurgaon with your BOBCARD One Credit Card ending in XX9907 on 08-04-2026."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.INCLUDE, result.decision)
        assertNotNull(result.transaction)
        assertEquals("BOBCARD (Bank of Baroda)", result.transaction!!.bank)
        assertEquals(849.0, result.transaction.amount, 0.01)
        assertEquals("9907", result.transaction.cardLastFour)
    }

    @Test
    fun `refund on credit card is included as REFUND`() {
        val sms = "Refund of Rs 450.00 has been credited to your HDFC Card xx5678 from BIGBASKET on 12-04-26 against original txn dated 02-04-26."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.INCLUDE, result.decision)
        assertNotNull(result.transaction)
        assertEquals(TransactionType.REFUND, result.transaction!!.type)
        assertEquals(450.0, result.transaction.amount, 0.01)
        assertEquals("HDFC Bank", result.transaction.bank)
        assertEquals("5678", result.transaction.cardLastFour)
        assertTrue(result.confidence >= 0.85)
    }

    @Test
    fun `foreign currency transaction is detected correctly`() {
        val sms = "USD 49.99 spent on your Axis Bank Card XX9876 at NETFLIX.COM/US on 13-APR-26. Foreign currency markup of 3.5% will be applied. INR equivalent will appear in statement."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.INCLUDE, result.decision)
        assertNotNull(result.transaction)
        assertEquals("USD", result.transaction!!.currency)
        assertEquals(49.99, result.transaction.amount, 0.01)
        assertEquals("Axis Bank", result.transaction.bank)
        assertEquals("9876", result.transaction.cardLastFour)
    }

    @Test
    fun `malformed SMS is excluded with low confidence`() {
        val sms = "Spent Rs. 2,4"
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertNotNull(result.excludeReason)
        assertNull(result.transaction)
        assertTrue(result.confidence <= 0.3)
    }

    @Test
    fun `bill due alert is excluded`() {
        val sms = "Your HDFC Bank Credit Card xx5678 bill of Rs 23,450.00 is due on 15-04-26. View your bill at hdfcbank.com/billview."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("BILL_DUE", result.excludeReason)
    }

    @Test
    fun `promotional offer is excluded`() {
        val sms = "Get flat 50% off + extra 10% cashback on travel bookings with HDFC Credit Cards this weekend. T&C apply. Visit hdfcbank.com/offers."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("OFFER", result.excludeReason)
    }

    @Test
    fun `future auto debit is excluded`() {
        val sms = "Dear Customer, Rs 2,500 will be auto debited via E-Mandate from your HDFC Card XX5678 on 12-04-26 for NETFLIX_SUBSCRIPTION. Please maintain sufficient limit."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("FUTURE_AUTO_DEBIT", result.excludeReason)
    }

    @Test
    fun `declined transaction is excluded`() {
        val sms = "Transaction Declined: Attempt to spend Rs. 9,999 on your ICICI Credit Card XX1122 at FOREIGN MERCHANT was declined due to insufficient credit limit."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("DECLINED", result.excludeReason)
    }

    @Test
    fun `EMI conversion is excluded`() {
        val sms = "Your Rs 75,000.00 spend on HDFC Card xx5678 at CROMA-ELECTRONICS has been converted to EMI of Rs 6,847/month for 12 months at 13% interest."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("EMI_CONVERSION", result.excludeReason)
    }

    @Test
    fun `finance charge is excluded`() {
        val sms = "Finance charge of Rs 1,250.45 + GST Rs 225.08 has been debited from your HDFC Credit Card xx5678 for late payment on bill dated 31-03-2026."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("FEE_OR_CHARGE", result.excludeReason)
    }

    @Test
    fun `credit card bill payment is excluded`() {
        val sms = "Payment of Rs 23,450.00 received towards your HDFC Bank Credit Card xx5678 on 11-04-26. Thank you."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("CARD_PAYMENT", result.excludeReason)
    }

    @Test
    fun `salary credit is excluded`() {
        val sms = "Dear Customer, Rs 50000 credited to your A/c XX4521 on 05-04-2026 by SALARY-ACMECORP. Avl Bal: Rs 1,52,300.45."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertTrue(result.excludeReason == "SAVINGS_ACCOUNT" || result.excludeReason == "UPI_BANK_ACCOUNT")
    }

    @Test
    fun `insurance premium debit is excluded`() {
        val sms = "Premium of Rs 12,500 debited from A/c XX4521 on 13-04-26 for HDFC Life Insurance Policy XYZ-2026. Renewal complete."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("INSURANCE", result.excludeReason)
    }

    @Test
    fun `SIP investment debit is excluded`() {
        val sms = "Your SIP of Rs 5,000 in Mirae Asset Large Cap Fund folio 12345678 has been debited from A/c XX4521 on 10-04-26."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("INVESTMENT", result.excludeReason)
    }

    @Test
    fun `balance alert is excluded`() {
        val sms = "Avl Bal in your A/C XX4521 as on 08-04-26 is INR 1,02,450.30. Call 18002586161 for details."
        val result = SmsParser.parseSingle(sms)

        assertEquals(Decision.EXCLUDE, result.decision)
        assertEquals("BALANCE_ALERT", result.excludeReason)
    }

    @Test
    fun `parser handles arbitrary list of SMS strings`() {
        val smsList = listOf(
            "INR 500.00 spent on SBI Credit Card xx1234 at FLIPKART on 01-01-2026. Avl Limit: INR 50,000.",
            "Your OTP is 123456. Valid for 3 minutes.",
            "Random non-banking message hello world"
        )
        val results = SmsParser.parseSms(smsList)

        assertEquals(3, results.size)
        assertEquals(Decision.INCLUDE, results[0].decision)
        assertEquals(Decision.EXCLUDE, results[1].decision)
        assertEquals(Decision.EXCLUDE, results[2].decision)
    }
}
