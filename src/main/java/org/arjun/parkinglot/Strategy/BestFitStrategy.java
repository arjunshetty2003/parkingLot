package org.arjun.parkinglot.Strategy;

import org.arjun.parkinglot.Enums.VehicleType;
import org.arjun.parkinglot.Models.ParkingSpot;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
@Primary
public class BestFitStrategy implements ParkingAllocationStrategy{

    @Override
    public Optional<ParkingSpot> allocate(
            VehicleType vehicleType,
            List<ParkingSpot> availableSpots) {

        return availableSpots.stream()
                .filter(ParkingSpot::isAvailable)
                .filter(spot -> spot.canFit(vehicleType))
                .min(Comparator.comparingInt(
                        spot -> spot.getSpotType().getSize()
                ));
    }
}
