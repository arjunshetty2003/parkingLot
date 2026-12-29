package org.arjun.parkinglot.Models;

import jakarta.persistence.*;
import org.arjun.parkinglot.Enums.PaymentStatus;
import org.arjun.parkinglot.Enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.Duration;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private ParkingTicket ticket;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant completedAt;
    private Instant feeCalculatedAt;
    private Instant expiresAt;

    protected Payment() {
    }

    public Payment(ParkingTicket ticket,
                   BigDecimal amount,
                   PaymentMethod paymentMethod) {
        this(ticket, amount, paymentMethod, Instant.now(), Duration.ofMinutes(15));
    }

    public Payment(ParkingTicket ticket, BigDecimal amount, PaymentMethod paymentMethod,
                   Instant calculatedAt, Duration validity) {
        if (validity.isNegative() || validity.isZero()) {
            throw new IllegalArgumentException("Payment validity must be positive");
        }

        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Invalid payment amount"
            );
        }

        this.ticket = ticket;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = PaymentStatus.PENDING;

        this.createdAt = calculatedAt;
        this.feeCalculatedAt = this.createdAt;
        this.expiresAt = this.createdAt.plus(validity);
    }

    public void markSuccessful(Instant time) {
        validatePending();

        if (isExpired(time)) {
            throw new IllegalStateException("Payment has expired");
        }
        paymentStatus = PaymentStatus.SUCCESS;
        completedAt = time;
    }

    public boolean expireIfDue(Instant time) {
        if (!isExpired(time)) {
            return false;
        }
        markFailed(time);
        return true;
    }

    public void markFailed() {
        markFailed(Instant.now());
    }

    private void markFailed(Instant time) {
        validatePending();

        paymentStatus = PaymentStatus.FAILED;
        completedAt = time;
    }

    private void validatePending() {
        if (paymentStatus != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Payment is already processed"
            );
        }
    }

    public Long getId() {
        return id;
    }

    public ParkingTicket getTicket() {
        return ticket;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Instant getFeeCalculatedAt() {
        return feeCalculatedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public boolean isPending() {
        return paymentStatus == PaymentStatus.PENDING;
    }

    public boolean isExpired(Instant time) {
        // Older rows may predate the nullable expiry column.
        Instant deadline = expiresAt != null ? expiresAt : createdAt.plus(Duration.ofMinutes(15));
        return isPending() && !time.isBefore(deadline);
    }
}
