package org.arjun.parkinglot.Strategy;

import org.arjun.parkinglot.Enums.VehicleType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.Duration;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class HourlyPricingStrategyTest {
    private final PricingStrategy pricing = new HourlyPrincingStrategy();

    @ParameterizedTest
    @CsvSource({"BIKE,PT0S,20", "CAR,PT1H,40", "CAR,PT1H0.000000001S,80", "TRUCK,PT90M,160"})
    void chargesEachStartedHour(VehicleType vehicle, String duration, long amount) {
        assertEquals(BigDecimal.valueOf(amount), pricing.calculateFee(vehicle, Duration.parse(duration)));
    }

    @Test
    void rejectsNegativeDuration() {
        assertThrows(IllegalArgumentException.class,
                () -> pricing.calculateFee(VehicleType.CAR, Duration.ofNanos(-1)));
    }
}
