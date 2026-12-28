package org.arjun.parkinglot.DTO;

import org.arjun.parkinglot.Enums.TicketStatus;
import org.arjun.parkinglot.Enums.VehicleType;

import java.time.Instant;

public record ParkingTicketResponse(Long ticketId,
                                    String registrationNumber,
                                    VehicleType vehicleType,
                                    String spotNumber,
                                    int floorNumber,
                                    Instant entryTime,
                                    Instant exitTime,
                                    TicketStatus ticketStatus) {
}
