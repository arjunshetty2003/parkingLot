package org.arjun.parkinglot.Repositories;

import org.arjun.parkinglot.Enums.TicketStatus;
import org.arjun.parkinglot.Models.ParkingTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;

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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT t
        FROM ParkingTicket t
        WHERE t.id = :ticketId
        """)
    Optional<ParkingTicket> findByIdForUpdate(
            @Param("ticketId") Long ticketId
    );

    @EntityGraph(attributePaths = {"vehicle", "parkingSpot.parkingFloor"})
    List<ParkingTicket> findByParkingSpotParkingFloorParkingLotIdOrderByIdDesc(
            Long lotId, Pageable page);
}
