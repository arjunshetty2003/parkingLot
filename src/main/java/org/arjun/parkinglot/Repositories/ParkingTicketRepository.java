package org.arjun.parkinglot.Repositories;

import org.arjun.parkinglot.Enums.TicketStatus;
import org.arjun.parkinglot.Models.ParkingTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, Long> {
    Optional<ParkingTicket> findByVehicleIdAndTicketStatus(
            Long vehicleId,
            TicketStatus ticketStatus
    );

    boolean existsByVehicleIdAndTicketStatus(
            Long vehicleId,
            TicketStatus ticketStatus
    );
}
