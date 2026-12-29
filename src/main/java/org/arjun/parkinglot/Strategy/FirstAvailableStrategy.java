package org.arjun.parkinglot.Strategy;

import org.arjun.parkinglot.Enums.VehicleType;
import org.arjun.parkinglot.Models.ParkingSpot;
import org.arjun.parkinglot.Repositories.ParkingSpotRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class FirstAvailableStrategy
        implements ParkingAllocationStrategy {

    private final ParkingSpotRepository spotRepository;

    public FirstAvailableStrategy(
            ParkingSpotRepository spotRepository) {
        this.spotRepository = spotRepository;
    }

    @Override
    public Optional<ParkingSpot> allocate(
            Long parkingLotId,
            VehicleType vehicleType) {

        return spotRepository.findAndLockFirstAvailableSpot(
                parkingLotId,
                vehicleType.name()
        );
    }
}