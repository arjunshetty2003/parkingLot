package org.arjun.parkinglot.Mappers;

import org.arjun.parkinglot.DTO.PaymentResponse;
import org.arjun.parkinglot.Models.Payment;

public final class PaymentMapper {
    private PaymentMapper() {}

    public static PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getTicket().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getCreatedAt(),
                payment.getCompletedAt(),
                payment.getExpiresAt()
        );
    }
}
