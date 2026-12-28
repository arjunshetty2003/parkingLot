package org.arjun.parkinglot.Repositories;

import org.arjun.parkinglot.Models.ParkingFloor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParkingFloorRepository
        extends JpaRepository<ParkingFloor, Long> {

    List<ParkingFloor> findByParkingLotId(Long parkingLotId);
}
