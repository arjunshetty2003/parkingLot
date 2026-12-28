package org.arjun.parkinglot.Services;

import org.arjun.parkinglot.DTO.PaymentResponse;
import org.arjun.parkinglot.Enums.PaymentMethod;
import org.arjun.parkinglot.Enums.PaymentStatus;
import org.arjun.parkinglot.Exceptions.BusinessRuleViolationException;
import org.arjun.parkinglot.Exceptions.ResourceNotFoundException;
import org.arjun.parkinglot.Mappers.PaymentMapper;
import org.arjun.parkinglot.Models.ParkingTicket;
import org.arjun.parkinglot.Models.Payment;
import org.arjun.parkinglot.Repositories.ParkingTicketRepository;
import org.arjun.parkinglot.Repositories.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    public PaymentResponse initiatePayment(
            Long ticketId,
            PaymentMethod paymentMethod) {

        ParkingTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        if (!ticket.isActive()) {
            throw new BusinessRuleViolationException(
                    "Ticket is already closed"
            );
        }

        if (paymentRepository.existsByTicketIdAndPaymentStatus(
                ticketId, PaymentStatus.PENDING)) {

            throw new BusinessRuleViolationException(
                    "Payment already pending"
            );
        }

        BigDecimal amount =
                parkingService.calculateOutstandingAmount(ticketId);

        if (amount.signum() <= 0) {
            throw new BusinessRuleViolationException(
                    "No outstanding balance"
            );
        }

        Payment payment = new Payment(
                ticket,
                amount,
                paymentMethod
        );

        Payment savedPayment = paymentRepository.save(payment);

        return PaymentMapper.toResponse(savedPayment);
    }

    @Transactional
    public void confirmPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        // Idempotency check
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

        payment.markSuccessful();

        ticket.grantExitGracePeriod(
                payment.getCompletedAt().plus(Duration.ofMinutes(15))
        );
    }

    @Transactional
    public void failPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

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

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        return PaymentMapper.toResponse(payment);
    }
}