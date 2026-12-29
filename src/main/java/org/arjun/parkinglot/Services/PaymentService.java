package org.arjun.parkinglot.Services;

import org.arjun.parkinglot.DTO.PaymentResponse;
import org.arjun.parkinglot.Enums.PaymentMethod;
import org.arjun.parkinglot.Enums.PaymentStatus;
import org.arjun.parkinglot.Exceptions.BusinessRuleViolationException;
import org.arjun.parkinglot.Exceptions.PaymentExpiredException;
import org.arjun.parkinglot.Exceptions.ResourceNotFoundException;
import org.arjun.parkinglot.Mappers.PaymentMapper;
import org.arjun.parkinglot.Models.ParkingTicket;
import org.arjun.parkinglot.Models.Payment;
import org.arjun.parkinglot.Repositories.ParkingTicketRepository;
import org.arjun.parkinglot.Repositories.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ParkingTicketRepository ticketRepository;
    private final ParkingService parkingService;
    private final Duration validity;
    private final Duration exitGrace;

    public PaymentService(
            PaymentRepository paymentRepository,
            ParkingTicketRepository ticketRepository,
            ParkingService parkingService,
            @Value("${parking.payment.expiry-minutes}") long expiryMinutes,
            @Value("${parking.exit.grace-period-minutes}") long graceMinutes) {

        this.paymentRepository = paymentRepository;
        this.ticketRepository = ticketRepository;
        this.parkingService = parkingService;
        this.validity = Duration.ofMinutes(expiryMinutes);
        this.exitGrace = Duration.ofMinutes(graceMinutes);
    }

    @Transactional(noRollbackFor = PaymentExpiredException.class)
    public PaymentResponse initiatePayment(
            Long ticketId,
            PaymentMethod paymentMethod) {

        ParkingTicket ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        if (!ticket.isActive()) {
            throw new BusinessRuleViolationException(
                    "Ticket is already closed"
            );
        }

        Instant now = Instant.now();
        Payment pending = paymentRepository.findByTicketIdAndPaymentStatus(
                ticketId, PaymentStatus.PENDING).orElse(null);
        if (pending != null && !pending.expireIfDue(now)) {

            throw new BusinessRuleViolationException(
                    "Payment already pending"
            );
        }

        if (pending != null) {
            // Release the partial unique index entry before Hibernate inserts the retry.
            paymentRepository.flush();
        }

        BigDecimal amount = parkingService.calculateOutstandingAmount(ticket, now);

        if (amount.signum() <= 0) {
            if (pending != null) {
                throw new PaymentExpiredException("Payment expired. No outstanding balance");
            }
            throw new BusinessRuleViolationException(
                    "No outstanding balance"
            );
        }

        Payment payment = new Payment(
                ticket,
                amount,
                paymentMethod, now, validity
        );

        Payment savedPayment = paymentRepository.save(payment);

        return PaymentMapper.toResponse(savedPayment);
    }

    @Transactional(noRollbackFor = PaymentExpiredException.class)
    public void confirmPayment(Long paymentId) {

        Payment payment = getPaymentWithTicketLock(paymentId);

        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
            return;
        }

        if (payment.getPaymentStatus() == PaymentStatus.FAILED) {
            throw new BusinessRuleViolationException(
                    "Payment has already failed"
            );
        }

        ParkingTicket ticket = payment.getTicket();

        if (!ticket.isActive()) {
            throw new BusinessRuleViolationException(
                    "Ticket is already closed"
            );
        }

        Instant now = Instant.now();
        if (payment.expireIfDue(now)) {
            throw new PaymentExpiredException(
                    "Payment has expired. Initiate a new payment."
            );
        }

        payment.markSuccessful(now);

        ticket.grantExitGracePeriod(
                payment.getCompletedAt().plus(exitGrace)
        );
    }

    @Transactional
    public void failPayment(Long paymentId) {

        Payment payment = getPaymentWithTicketLock(paymentId);

        if (payment.getPaymentStatus() == PaymentStatus.FAILED) {
            return;
        }

        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
            throw new BusinessRuleViolationException(
                    "Successful payment cannot be marked as failed"
            );
        }

        payment.markFailed();
    }

    @Transactional
    public PaymentResponse getPayment(Long paymentId) {

        Payment payment = getPaymentWithTicketLock(paymentId);
        payment.expireIfDue(Instant.now());

        return PaymentMapper.toResponse(payment);
    }

    private Payment getPaymentWithTicketLock(Long paymentId) {

        Long ticketId = paymentRepository
                .findTicketIdByPaymentId(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        return paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));
    }
}