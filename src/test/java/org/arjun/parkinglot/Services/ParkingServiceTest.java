package org.arjun.parkinglot.Services;

import org.arjun.parkinglot.Enums.*;
import org.arjun.parkinglot.Exceptions.*;
import org.arjun.parkinglot.Models.*;
import org.arjun.parkinglot.Repositories.*;
import org.arjun.parkinglot.Strategy.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParkingServiceTest {
    @Mock ParkingAllocationStrategy allocation;
    @Mock VehicleRepository vehicles;
    @Mock GateRepository gates;
    @Mock ParkingTicketRepository tickets;
    @Mock ParkingSpotRepository spots;
    @Mock PricingStrategy pricing;
    @Mock PaymentRepository payments;
    @InjectMocks ParkingService parking;

    private final ParkingLot lot = new ParkingLot("Lot", "Road");
    private final ParkingSpot spot = lot.addFloor(1).addSpot("A", SpotType.MEDIUM);
    private final Vehicle car = new Vehicle("ABC", VehicleType.CAR);
    private final ParkingTicket ticket = new ParkingTicket(car, spot);

    private void gate(GateType type) {
        ReflectionTestUtils.setField(lot, "id", 3L);
        when(gates.findById(2L)).thenReturn(Optional.of(lot.addGate("G", type)));
    }

    private void parked() {
        gate(GateType.EXIT);
        spot.occupy(VehicleType.CAR);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        when(tickets.findByIdForUpdate(1L)).thenReturn(Optional.of(ticket));
    }

    @Test
    void entryOccupiesAllocatedSpot() {
        gate(GateType.ENTRY);
        when(vehicles.findByRegistrationNumber("ABC")).thenReturn(Optional.of(car));
        when(allocation.allocate(3L, VehicleType.CAR)).thenReturn(Optional.of(spot));
        when(tickets.save(any(ParkingTicket.class))).thenAnswer(call -> call.getArgument(0));
        assertEquals("A", parking.parkVehicle(2L, "ABC", VehicleType.CAR).spotNumber());
        assertFalse(spot.isAvailable());
    }

    @Test
    void duplicateEntryDoesNotAllocate() {
        gate(GateType.ENTRY);
        ReflectionTestUtils.setField(car, "id", 4L);
        when(vehicles.findByRegistrationNumber("ABC")).thenReturn(Optional.of(car));
        when(tickets.existsByVehicleIdAndTicketStatus(4L, TicketStatus.ACTIVE)).thenReturn(true);
        assertThrows(BusinessRuleViolationException.class, () -> parking.parkVehicle(2L, "ABC", VehicleType.CAR));
        verifyNoInteractions(allocation);
    }

    @Test
    void pendingPaymentBlocksCheckout() {
        parked();
        Payment payment = new Payment(ticket, BigDecimal.TEN, PaymentMethod.UPI);
        when(payments.findByTicketIdAndPaymentStatus(1L, PaymentStatus.PENDING)).thenReturn(Optional.of(payment));
        assertThrows(BusinessRuleViolationException.class, () -> parking.checkout(1L, 2L));
        assertTrue(payment.isPending());
        assertTrue(ticket.isActive());
        verifyNoInteractions(pricing);
    }

    @Test
    void expiredQuoteDoesNotCountTowardsBalance() {
        parked();
        Payment payment = new Payment(ticket, BigDecimal.TEN, PaymentMethod.UPI,
                Instant.now().minusSeconds(901), Duration.ofMinutes(15));
        when(payments.findByTicketIdAndPaymentStatus(1L, PaymentStatus.PENDING)).thenReturn(Optional.of(payment));
        when(pricing.calculateFee(eq(VehicleType.CAR), any())).thenReturn(BigDecimal.valueOf(80));
        when(payments.getTotalPaidAmount(1L, PaymentStatus.SUCCESS)).thenReturn(BigDecimal.valueOf(40));
        var error = assertThrows(PaymentRequiredException.class, () -> parking.checkout(1L, 2L));
        assertEquals("Outstanding balance: 40", error.getMessage());
        assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());
        assertTrue(ticket.isActive());
        assertFalse(spot.isAvailable());
    }

    @Test
    void graceAllowsExitWithoutRepricing() {
        parked();
        ticket.grantExitGracePeriod(Instant.now().plusSeconds(900));
        parking.checkout(1L, 2L);
        assertFalse(ticket.isActive());
        assertTrue(spot.isAvailable());
        verifyNoInteractions(pricing);
        assertThrows(BusinessRuleViolationException.class, () -> parking.checkout(1L, 2L));
    }
}
