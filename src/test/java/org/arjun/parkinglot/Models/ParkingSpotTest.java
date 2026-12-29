package org.arjun.parkinglot.Models;

import org.arjun.parkinglot.Enums.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ParkingSpotTest {
    @ParameterizedTest
    @CsvSource({"SMALL,true,false,false", "MEDIUM,true,true,false", "LARGE,true,true,true"})
    void compatibility(SpotType type, boolean bike, boolean car, boolean truck) {
        ParkingSpot spot = new ParkingSpot("A", type, null);
        assertEquals(bike, spot.canFit(VehicleType.BIKE));
        assertEquals(car, spot.canFit(VehicleType.CAR));
        assertEquals(truck, spot.canFit(VehicleType.TRUCK));
    }

    @Test
    void invalidTransitionsLeaveOccupancyUnchanged() {
        ParkingSpot spot = new ParkingSpot("A", SpotType.SMALL, null);
        assertThrows(IllegalArgumentException.class, () -> spot.occupy(VehicleType.CAR));
        assertTrue(spot.isAvailable());
        spot.occupy(VehicleType.BIKE);
        assertThrows(IllegalStateException.class, () -> spot.occupy(VehicleType.BIKE));
        assertEquals(SpotStatus.OCCUPIED, spot.getSpotStatus());
        spot.release();
        assertTrue(spot.isAvailable());
        assertThrows(IllegalStateException.class, spot::release);
    }
}
