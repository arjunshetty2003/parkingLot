package org.arjun.parkinglot.DTO;

import jakarta.validation.constraints.*;
import org.arjun.parkinglot.Enums.VehicleType;

public record ParkVehicleRequest(

        @NotNull(message = "Gate ID is required")
        @Positive(message = "Gate ID must be positive")
        Long gateId,

        @NotBlank(message = "Registration number is required")
        @Size(max = 20)
        String registrationNumber,

        @NotNull(message = "Vehicle type is required")
        VehicleType vehicleType

) {}