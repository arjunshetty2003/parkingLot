package org.arjun.parkinglot.Mappers;

import org.arjun.parkinglot.DTO.ParkingTicketResponse;
import org.arjun.parkinglot.Models.ParkingTicket;

public final class ParkingTicketMapper {
    public static ParkingTicketResponse toResponse(
            ParkingTicket ticket) {

        return new ParkingTicketResponse(
                ticket.getId(),
                ticket.getVehicle().getRegistrationNumber(),
                ticket.getVehicle().getVehicleType(),
                ticket.getParkingSpot().getSpotNumber(),
                ticket.getParkingSpot().getParkingFloor().getFloorNumber(),
                ticket.getEntryTime(),
                ticket.getExitTime(),
                ticket.getTicketStatus()
        );
    }
}
