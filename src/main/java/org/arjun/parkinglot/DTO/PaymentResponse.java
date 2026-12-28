package org.arjun.parkinglot.DTO;

import org.arjun.parkinglot.Enums.PaymentMethod;
import org.arjun.parkinglot.Enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(Long paymentId,
                              Long ticketId,
                              BigDecimal amount,
                              PaymentMethod paymentMethod,
                              PaymentStatus paymentStatus,
                              Instant createdAt,
                              Instant completedAt,
                              Instant expiresAt) {
}
