package org.arjun.parkinglot.Repositories;

import org.arjun.parkinglot.Enums.SpotStatus;
import org.arjun.parkinglot.Models.ParkingSpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {
    List<ParkingSpot> findByParkingFloorParkingLotIdAndSpotStatus(
            Long parkingLotId,
            SpotStatus spotStatus
    );
}
