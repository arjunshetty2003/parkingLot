package org.arjun.parkinglot.DTO;

import org.arjun.parkinglot.Enums.VehicleType;

public record ParkVehicleRequest(Long gateId,
                                 String registrationNumber,
                                 VehicleType vehicleType) {
}
