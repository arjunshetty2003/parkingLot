package org.arjun.parkinglot.Services;

import org.arjun.parkinglot.Enums.*;
import org.arjun.parkinglot.Exceptions.*;
import org.arjun.parkinglot.Models.*;
import org.arjun.parkinglot.Repositories.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {
    @Mock PaymentRepository payments;
    @Mock ParkingTicketRepository tickets;
    @Mock ParkingService parking;
    private final ParkingTicket ticket = new ParkingTicket(null, null);

    private PaymentService service() {
        when(tickets.findByIdForUpdate(1L)).thenReturn(Optional.of(ticket));
        return new PaymentService(payments, tickets, parking, 15, 15);
    }

    private Payment attempt(int ageMinutes) {
        return new Payment(ticket, BigDecimal.TEN, PaymentMethod.CARD,
                Instant.now().minus(Duration.ofMinutes(ageMinutes)), Duration.ofMinutes(15));
    }

    private void lookup(Payment payment) {
        when(payments.findTicketIdByPaymentId(2L)).thenReturn(Optional.of(1L));
        when(payments.findById(2L)).thenReturn(Optional.of(payment));
    }

    @Test
    void retryFlushesFailureBeforeSavingNewQuote() {
        Payment old = attempt(16);
        when(payments.findByTicketIdAndPaymentStatus(1L, PaymentStatus.PENDING)).thenReturn(Optional.of(old));
        when(parking.calculateOutstandingAmount(eq(ticket), any())).thenReturn(BigDecimal.valueOf(40));
        when(payments.save(any(Payment.class))).thenAnswer(call -> call.getArgument(0));
        var response = service().initiatePayment(1L, PaymentMethod.UPI);
        assertEquals(PaymentStatus.FAILED, old.getPaymentStatus());
        assertEquals(BigDecimal.valueOf(40), response.amount());
        assertEquals(PaymentStatus.PENDING, response.paymentStatus());
        assertEquals(Duration.ofMinutes(15), Duration.between(response.createdAt(), response.expiresAt()));
        var order = inOrder(tickets, payments);
        order.verify(tickets).findByIdForUpdate(1L);
        order.verify(payments).flush();
        order.verify(payments).save(any(Payment.class));
    }

    @Test
    void liveAttemptBlocksRetry() {
        when(payments.findByTicketIdAndPaymentStatus(1L, PaymentStatus.PENDING)).thenReturn(Optional.of(attempt(0)));
        PaymentService service = service();
        assertThrows(BusinessRuleViolationException.class, () -> service.initiatePayment(1L, PaymentMethod.UPI));
        verifyNoInteractions(parking);
        verify(payments, never()).save(any());
    }

    @Test
    void noBalancePreventsPayment() {
        when(parking.calculateOutstandingAmount(eq(ticket), any())).thenReturn(BigDecimal.ZERO);
        PaymentService service = service();
        assertThrows(BusinessRuleViolationException.class, () -> service.initiatePayment(1L, PaymentMethod.CASH));
        verify(payments, never()).save(any());
    }

    @Test
    void confirmationLocksBeforeLoadingAndDoesNotExtendGraceOnReplay() {
        Payment payment = attempt(14);
        lookup(payment);
        PaymentService service = service();
        service.confirmPayment(2L);
        Instant completed = payment.getCompletedAt();
        service.confirmPayment(2L);
        assertEquals(completed, payment.getCompletedAt());
        assertEquals(PaymentStatus.SUCCESS, payment.getPaymentStatus());
        assertTrue(ticket.isWithinExitGracePeriod(completed.plusSeconds(900)));
        assertFalse(ticket.isWithinExitGracePeriod(completed.plusSeconds(900).plusNanos(1)));
        var order = inOrder(tickets, payments);
        order.verify(tickets).findByIdForUpdate(1L);
        order.verify(payments).findById(2L);
        assertThrows(BusinessRuleViolationException.class, () -> service.failPayment(2L));
    }

    @Test
    void expiredConfirmationFailsWithoutGrace() {
        Payment payment = attempt(16);
        lookup(payment);
        PaymentService service = service();
        assertThrows(PaymentExpiredException.class, () -> service.confirmPayment(2L));
        assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());
        assertFalse(ticket.isWithinExitGracePeriod(Instant.now()));
    }

    @Test
    void readingExpiredPaymentReturnsFailure() {
        lookup(attempt(16));
        assertEquals(PaymentStatus.FAILED, service().getPayment(2L).paymentStatus());
    }

    @Test
    void repeatedFailureIsIdempotentAndCannotBeConfirmed() {
        Payment payment = attempt(0);
        lookup(payment);
        PaymentService service = service();
        service.failPayment(2L);
        Instant completed = payment.getCompletedAt();
        service.failPayment(2L);
        assertEquals(completed, payment.getCompletedAt());
        assertThrows(BusinessRuleViolationException.class, () -> service.confirmPayment(2L));
    }
}
