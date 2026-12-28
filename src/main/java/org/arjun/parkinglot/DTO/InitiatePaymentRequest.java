package org.arjun.parkinglot.DTO;

import org.arjun.parkinglot.Enums.PaymentMethod;

public record InitiatePaymentRequest(Long ticketId,
                                     PaymentMethod paymentMethod) {
}
