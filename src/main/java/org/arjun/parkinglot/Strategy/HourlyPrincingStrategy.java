package org.arjun.parkinglot.Strategy;

import org.arjun.parkinglot.Enums.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;

@Component
public class HourlyPrincingStrategy implements PricingStrategy{

    @Override
    public BigDecimal calculateFee(VehicleType vehicleType, Duration duration) {
        if (duration.isNegative()){
            throw new IllegalArgumentException("Duration cannot be negative");
        }
        long hours = duration.toHours();

        if (duration.compareTo(Duration.ofHours(hours)) > 0) {
            hours++;
        }

        hours = Math.max(1, hours);

        BigDecimal hourlyRate = switch (vehicleType) {
            case BIKE -> BigDecimal.valueOf(20);
            case CAR -> BigDecimal.valueOf(40);
            case TRUCK -> BigDecimal.valueOf(80);
        };

        return hourlyRate.multiply(BigDecimal.valueOf(hours));
    }
}
