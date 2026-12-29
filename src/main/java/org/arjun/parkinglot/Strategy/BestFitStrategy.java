package org.arjun.parkinglot.Strategy;

import org.arjun.parkinglot.Enums.VehicleType;
import org.arjun.parkinglot.Models.ParkingSpot;
import org.arjun.parkinglot.Repositories.ParkingSpotRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Primary
public class BestFitStrategy
        implements ParkingAllocationStrategy {

    private final ParkingSpotRepository spotRepository;

    public BestFitStrategy(
            ParkingSpotRepository spotRepository) {

        this.spotRepository = spotRepository;
    }

    @Override
    public Optional<ParkingSpot> allocate(
            Long parkingLotId,
            VehicleType vehicleType) {

        return spotRepository.findAndLockBestAvailableSpot(
                parkingLotId,
                vehicleType.name()
        );
    }
}