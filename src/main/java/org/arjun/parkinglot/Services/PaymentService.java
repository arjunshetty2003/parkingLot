package org.arjun.parkinglot.Services;

import jakarta.transaction.Transactional;
import org.arjun.parkinglot.Enums.PaymentStatus;
import org.arjun.parkinglot.Models.ParkingTicket;
import org.arjun.parkinglot.Models.Payment;
import org.arjun.parkinglot.Repositories.ParkingTicketRepository;
import org.arjun.parkinglot.Repositories.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final ParkingTicketRepository ticketRepository;
    private final ParkingService parkingService;

    public PaymentService(
            PaymentRepository paymentRepository,
            ParkingTicketRepository ticketRepository,
            ParkingService parkingService) {

        this.paymentRepository = paymentRepository;
        this.ticketRepository = ticketRepository;
        this.parkingService = parkingService;
    }

    @Transactional
    public void confirmPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found"));

        // Idempotency check
        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
            return;
        }

        if (payment.getPaymentStatus() == PaymentStatus.FAILED) {
            throw new IllegalStateException("Payment has already failed");
        }

        ParkingTicket ticket = payment.getTicket();

        if (!ticket.isActive()) {
            throw new IllegalStateException("Ticket is already closed");
        }

        payment.markSuccessful();

        ticket.grantExitGracePeriod(
                payment.getCompletedAt().plus(Duration.ofMinutes(15))
        );
    }

    @Transactional
    public void failPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found"));

        if (payment.getPaymentStatus() == PaymentStatus.FAILED) {
            return;
        }

        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Successful payment cannot be marked as failed"
            );
        }

        payment.markFailed();
    }
}
