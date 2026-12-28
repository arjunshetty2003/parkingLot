package org.arjun.parkinglot.DTO;

public record CheckoutRequest(
        Long ticketId,
        Long exitGateId
) {
}
