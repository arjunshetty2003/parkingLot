package org.arjun.parkinglot.Repositories;

import org.arjun.parkinglot.Models.ParkingFloor;
import org.arjun.parkinglot.Models.ParkingLot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingLotRepository extends JpaRepository<ParkingLot, Long> {

}
