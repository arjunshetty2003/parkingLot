package org.arjun.parkinglot.DTO;

import java.math.BigDecimal;

public record ParkingFeeResponse(Long ticketId,
                                 BigDecimal totalFee,
                                 BigDecimal totalPaid,
                                 BigDecimal outstandingAmount) {
}
