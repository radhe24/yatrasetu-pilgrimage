package com.yatrasetu.app

import android.app.Activity
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.domain.model.BookingCartItem
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.CancellationRefundCalculator
import com.yatrasetu.app.domain.model.PaymentTransaction
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.TempleTimeSlot
import com.yatrasetu.app.ui.checkout.CheckoutUiState
import com.yatrasetu.app.ui.components.parseUpiPaymentResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckoutAndPaymentLogicTest {

    @Test
    fun qrPassRemainsLockedWhilePaymentPendingAndUnlocksAfterPaid() {
        val pendingBooking = BookingRecord(
            bookingId = "YS-TRA-100101",
            uid = "u1",
            serviceType = ServiceType.TRAIN.code,
            title = "12727 Godavari Express",
            amountInr = 1240,
            status = "PENDING_PAYMENT",
            paymentStatus = "UNPAID_PENDING",
            liveStage = "PAYMENT_PENDING"
        )
        assertTrue(pendingBooking.isPaymentPending)
        assertFalse(pendingBooking.isQrUnlocked)
        assertEquals("PAYMENT PENDING", pendingBooking.stageDisplayLabel)

        val paidBooking = pendingBooking.copy(
            status = "CONFIRMED",
            paymentStatus = "PAID",
            liveStage = "TICKET_CONFIRMED",
            upiAppUsed = "PhonePe",
            paidToNumber = BookingRepository.MERCHANT_UPI_NUMBER
        )
        assertFalse(paidBooking.isPaymentPending)
        assertTrue(paidBooking.isQrUnlocked)
        assertEquals("TICKET CONFIRMED", paidBooking.stageDisplayLabel)
    }

    @Test
    fun merchantPayeeNumberAndFiveMinuteTimerMatchRequirements() {
        assertEquals("9381254685", BookingRepository.MERCHANT_UPI_NUMBER)
        assertEquals(5L * 60L * 1000L, BookingRepository.PAYMENT_TIMER_DURATION_MS)

        val payment = PaymentTransaction(
            paymentId = "PAY-123456",
            uid = "u1",
            totalAmountInr = 2500
        )
        assertEquals("9381254685", payment.payeeNumber)
        assertTrue(payment.upiId.startsWith("9381254685@"))
    }

    @Test
    fun checkoutUiStateComputesTotalsAndFormattedFiveMinuteTimer() {
        val cart = listOf(
            BookingCartItem(itemId = "1", serviceType = "TRAIN", title = "Train", totalPriceInr = 1200),
            BookingCartItem(itemId = "2", serviceType = "STAY", title = "Hotel", totalPriceInr = 1800)
        )
        val state = CheckoutUiState(
            cartItems = cart,
            activeCheckoutItems = cart,
            remainingSeconds = 299
        )
        assertEquals(3000, state.baseFareInr)
        assertEquals(90, state.taxesAndFeesInr)
        assertEquals(3090, state.grandTotalInr)
        assertEquals("04:59", state.formattedTimer)
        assertFalse(state.isTimerExpired)

        val expiredState = state.copy(remainingSeconds = 0)
        assertEquals("00:00", expiredState.formattedTimer)
        assertTrue(expiredState.isTimerExpired)
    }

    @Test
    fun templeTimeSlotComputesRemainingSeatsAndAdminClosedOrFullState() {
        val openSlot = TempleTimeSlot(
            id = "slot_morning",
            label = "Morning Suprabhata Darshan",
            startTime = "06:00",
            endTime = "09:00",
            capacity = 200,
            bookedCount = 150,
            status = "Open"
        )
        assertEquals(50, openSlot.remainingSeats)
        assertFalse(openSlot.isClosedOrFull)
        assertEquals("06:00 – 09:00 · Morning Suprabhata Darshan", openSlot.timeRangeLabel)

        val closedSlot = openSlot.copy(bookedCount = 40, status = "Closed")
        assertTrue(closedSlot.isClosedOrFull)

        val fullSlot = openSlot.copy(bookedCount = 200, status = "Full")
        assertEquals(0, fullSlot.remainingSeats)
        assertTrue(fullSlot.isClosedOrFull)
    }

    @Test
    fun upiResponseRequiresStrictSuccessAndRejectsFailurePendingOrCancel() {
        val success = parseUpiPaymentResponse(
            resultCode = Activity.RESULT_OK,
            responseString = "txnId=TXN1&responseCode=00&Status=SUCCESS&ApprovalRefNo=UTR424242"
        )
        assertTrue(success.isSuccess)
        assertEquals("SUCCESS", success.status)
        assertEquals("UTR424242", success.txnRef)

        val failed = parseUpiPaymentResponse(
            resultCode = Activity.RESULT_OK,
            responseString = "txnId=TXN2&responseCode=U16&Status=FAILURE"
        )
        assertFalse(failed.isSuccess)
        assertEquals("FAILED", failed.status)

        val pending = parseUpiPaymentResponse(
            resultCode = Activity.RESULT_OK,
            responseString = "txnId=TXN3&Status=SUBMITTED"
        )
        assertFalse(pending.isSuccess)
        assertEquals("PENDING", pending.status)

        val canceled = parseUpiPaymentResponse(
            resultCode = Activity.RESULT_CANCELED,
            responseString = "Status=SUCCESS"
        )
        assertFalse(canceled.isSuccess)
        assertEquals("FAILED", canceled.status)

        val emptyOk = parseUpiPaymentResponse(
            resultCode = Activity.RESULT_OK,
            responseString = ""
        )
        assertFalse(emptyOk.isSuccess)
        assertEquals("UNVERIFIED", emptyOk.status)
    }

    @Test
    fun cancellationRefundCalculatorComputesTimeSlabsAccurately() {
        val nowCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 17, 10, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val now = nowCal.timeInMillis

        // 1. Grace window (booked 10 mins ago, travel in 3 days) -> 100% refund
        val graceBooking = BookingRecord(
            bookingId = "YS-TRN-1",
            serviceType = "TRAIN",
            travelDate = "2026-12-20",
            slotTime = "10:00",
            amountInr = 2000,
            createdAt = now - 10 * 60_000L
        )
        val graceQuote = CancellationRefundCalculator.computeQuote(graceBooking, now)
        assertEquals(100, graceQuote.refundPercent)
        assertEquals(0, graceQuote.cancellationFeeInr)
        assertEquals(2000, graceQuote.refundAmountInr)

        // 2. 48+ hours remaining -> 90% refund (10% deduction)
        val earlyBooking = graceBooking.copy(createdAt = now - 5 * 3_600_000L)
        val earlyQuote = CancellationRefundCalculator.computeQuote(earlyBooking, now)
        assertEquals(90, earlyQuote.refundPercent)
        assertEquals(200, earlyQuote.cancellationFeeInr)
        assertEquals(1800, earlyQuote.refundAmountInr)
        assertEquals("REFUND_INITIATED", earlyQuote.refundStatusCode)

        // 3. 24-48 hours remaining (travel 2026-12-18 20:00 = +34h) -> 75% refund
        val stdBooking = earlyBooking.copy(travelDate = "2026-12-18", slotTime = "20:00")
        val stdQuote = CancellationRefundCalculator.computeQuote(stdBooking, now)
        assertEquals(75, stdQuote.refundPercent)
        assertEquals(500, stdQuote.cancellationFeeInr)
        assertEquals(1500, stdQuote.refundAmountInr)

        // 4. 4-24 hours remaining (travel Today 20:00 = +10h) -> 50% refund
        val sameDayBooking = earlyBooking.copy(travelDate = "2026-12-17", slotTime = "20:00")
        val sameDayQuote = CancellationRefundCalculator.computeQuote(sameDayBooking, now)
        assertEquals(50, sameDayQuote.refundPercent)
        assertEquals(1000, sameDayQuote.cancellationFeeInr)
        assertEquals(1000, sameDayQuote.refundAmountInr)

        // 5. Under 4 hours remaining (travel Today 12:00 = +2h) -> 0% refund
        val lateBooking = earlyBooking.copy(travelDate = "2026-12-17", slotTime = "12:00")
        val lateQuote = CancellationRefundCalculator.computeQuote(lateBooking, now)
        assertEquals(0, lateQuote.refundPercent)
        assertEquals(2000, lateQuote.cancellationFeeInr)
        assertEquals(0, lateQuote.refundAmountInr)
        assertEquals("NO_REFUND", lateQuote.refundStatusCode)
    }
}
