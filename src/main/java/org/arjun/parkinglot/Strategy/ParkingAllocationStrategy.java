package org.arjun.parkinglot.Strategy;

import org.arjun.parkinglot.Enums.VehicleType;
import org.arjun.parkinglot.Models.ParkingSpot;

import java.util.Optional;

public interface ParkingAllocationStrategy {

    Optional<ParkingSpot> allocate(
            Long parkingLotId,
            VehicleType vehicleType
    );
}