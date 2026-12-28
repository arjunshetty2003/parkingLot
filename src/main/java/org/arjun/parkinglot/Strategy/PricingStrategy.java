package org.arjun.parkinglot.Strategy;

import org.arjun.parkinglot.Enums.VehicleType;
import org.arjun.parkinglot.Models.Vehicle;

import java.math.BigDecimal;
import java.time.Duration;

public interface PricingStrategy {
    public BigDecimal calculateFee(VehicleType vehicleType, Duration duration);
}
