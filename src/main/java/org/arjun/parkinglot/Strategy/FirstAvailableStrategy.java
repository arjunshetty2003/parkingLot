package org.arjun.parkinglot.Strategy;

import org.arjun.parkinglot.Enums.VehicleType;
import org.arjun.parkinglot.Models.ParkingSpot;
import org.arjun.parkinglot.Repositories.ParkingLotRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class FirstAvailableStrategy  implements ParkingAllocationStrategy {
    @Override
    public Optional<ParkingSpot> allocate(
            VehicleType vehicleType,
            List<ParkingSpot> availableSpots) {

        return availableSpots.stream()
                .filter(ParkingSpot::isAvailable)
                .filter(spot -> spot.canFit(vehicleType))
                .findFirst();
    }
}
