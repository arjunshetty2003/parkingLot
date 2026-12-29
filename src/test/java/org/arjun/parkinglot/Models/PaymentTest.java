package org.arjun.parkinglot.Models;

import org.arjun.parkinglot.Enums.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {
    private final Payment payment = new Payment(new ParkingTicket(null, null), BigDecimal.TEN, PaymentMethod.UPI);
    private final Instant deadline = payment.getCreatedAt().plusSeconds(900);

    @Test
    void successJustBeforeExpiryIsFinal() {
        assertEquals(deadline, payment.getExpiresAt());
        Instant now = deadline.minusNanos(1);
        assertFalse(payment.expireIfDue(now));
        payment.markSuccessful(now);
        assertEquals(now, payment.getCompletedAt());
        assertFalse(payment.expireIfDue(deadline));
        assertEquals(PaymentStatus.SUCCESS, payment.getPaymentStatus());
        assertThrows(IllegalStateException.class, payment::markFailed);
    }

    @Test
    void expiryIsInclusiveAndOnlyProcessedOnce() {
        assertTrue(payment.isExpired(deadline.plusNanos(1)));
        assertThrows(IllegalStateException.class, () -> payment.markSuccessful(deadline));
        assertTrue(payment.expireIfDue(deadline));
        assertFalse(payment.expireIfDue(deadline.plusSeconds(10)));
        assertEquals(deadline, payment.getCompletedAt());
        assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());
    }

    @Test
    void explicitFailureIsFinal() {
        payment.markFailed();
        assertThrows(IllegalStateException.class, () -> payment.markSuccessful(deadline.minusSeconds(1)));
        assertThrows(IllegalStateException.class, payment::markFailed);
    }

    @Test
    void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Payment(null, BigDecimal.TEN.negate(), PaymentMethod.CARD));
    }
}
