package org.arjun.parkinglot.Services;

import org.arjun.parkinglot.DTO.ParkingFeeResponse;
import org.arjun.parkinglot.DTO.ParkingTicketResponse;
import org.arjun.parkinglot.Enums.*;
import org.arjun.parkinglot.Exceptions.*;
import org.arjun.parkinglot.Mappers.ParkingTicketMapper;
import org.arjun.parkinglot.Models.Gate;
import org.arjun.parkinglot.Models.ParkingSpot;
import org.arjun.parkinglot.Models.ParkingTicket;
import org.arjun.parkinglot.Models.Payment;
import org.arjun.parkinglot.Models.Vehicle;
import org.arjun.parkinglot.Repositories.*;
import org.arjun.parkinglot.Strategy.ParkingAllocationStrategy;
import org.arjun.parkinglot.Strategy.PricingStrategy;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

@Service
public class ParkingService {

    private final ParkingAllocationStrategy parkingAllocationStrategy;
    private final VehicleRepository vehicleRepository;
    private final GateRepository gateRepository;
    private final ParkingSpotRepository spotRepository;
    private final ParkingTicketRepository ticketRepository;
    private final PricingStrategy pricingStrategy;
    private final PaymentRepository paymentRepository;

    public ParkingService(
            ParkingAllocationStrategy parkingAllocationStrategy,
            VehicleRepository vehicleRepository,
            GateRepository gateRepository,
            ParkingTicketRepository ticketRepository,
            ParkingSpotRepository spotRepository,
            PricingStrategy pricingStrategy,
            PaymentRepository paymentRepository) {

        this.parkingAllocationStrategy = parkingAllocationStrategy;
        this.vehicleRepository = vehicleRepository;
        this.gateRepository = gateRepository;
        this.ticketRepository = ticketRepository;
        this.spotRepository = spotRepository;
        this.pricingStrategy = pricingStrategy;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public ParkingTicketResponse parkVehicle(
            Long gateId,
            String registrationNumber,
            VehicleType vehicleType) {

        Gate gate = gateRepository.findById(gateId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Gate not found"));

        if (!gate.isOperational()) {
            throw new BusinessRuleViolationException(
                    "Gate is not operational");
        }

        if (gate.getGateType() != GateType.ENTRY) {
            throw new IllegalArgumentException("Not an entry gate");
        }

        Vehicle vehicle = vehicleRepository
                .findByRegistrationNumber(registrationNumber)
                .orElseGet(() -> vehicleRepository.save(
                        new Vehicle(registrationNumber, vehicleType)
                ));

        if (vehicle.getVehicleType() != vehicleType) {
            throw new IllegalArgumentException("Vehicle type mismatch");
        }

        if (ticketRepository.existsByVehicleIdAndTicketStatus(
                vehicle.getId(), TicketStatus.ACTIVE)) {

            throw new BusinessRuleViolationException(
                    "Vehicle is already parked");
        }

        Long parkingLotId = gate.getParkingLot().getId();

        ParkingSpot spot = parkingAllocationStrategy
                .allocate(parkingLotId, vehicleType)
                .orElseThrow(() ->
                        new ParkingFullException(
                                "No suitable spot currently available"
                        ));

        spot.occupy(vehicleType);

        ParkingTicket ticket = new ParkingTicket(vehicle, spot);

        ParkingTicket savedTicket = ticketRepository.save(ticket);

        return ParkingTicketMapper.toResponse(savedTicket);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateFee(Long ticketId) {

        ParkingTicket ticket = getActiveTicket(ticketId);

        return pricingStrategy.calculateFee(
                ticket.getVehicle().getVehicleType(),
                ticket.getParkingDuration()
        );
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateOutstandingAmount(Long ticketId) {

        ParkingTicket ticket = getActiveTicket(ticketId);

        return calculateOutstandingAmount(ticket, Instant.now());
    }

    @Transactional(noRollbackFor = PaymentRequiredException.class)
    public void checkout(Long ticketId, Long exitGateId) {

        Gate gate = gateRepository.findById(exitGateId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Gate not found"));

        if (!gate.isOperational()) {
            throw new BusinessRuleViolationException(
                    "Gate is not operational");
        }

        if (gate.getGateType() != GateType.EXIT) {
            throw new IllegalArgumentException("Not an exit gate");
        }

        ParkingTicket ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        if (!ticket.isActive()) {
            throw new BusinessRuleViolationException("Ticket is already closed");
        }

        ParkingSpot spot = ticket.getParkingSpot();

        Long parkingLotId = spot.getParkingFloor()
                .getParkingLot().getId();

        if (!parkingLotId.equals(gate.getParkingLot().getId())) {
            throw new IllegalArgumentException("Invalid exit gate");
        }

        Instant exitTime = Instant.now();
        Payment pending = paymentRepository.findByTicketIdAndPaymentStatus(
                ticketId, PaymentStatus.PENDING).orElse(null);
        if (pending != null && !pending.expireIfDue(exitTime)) {

            throw new BusinessRuleViolationException(
                    "Payment is still pending");
        }

        BigDecimal outstandingAmount =
                calculateOutstandingAmount(ticket, exitTime);

        if (outstandingAmount.signum() > 0) {
            throw new PaymentRequiredException(
                    "Outstanding balance: " + outstandingAmount);
        }

        ticket.close(exitTime);
        spot.release();
    }

    private ParkingTicket getActiveTicket(Long ticketId) {

        ParkingTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        if (!ticket.isActive()) {
            throw new BusinessRuleViolationException(
                    "Ticket is already closed");
        }

        return ticket;
    }

    BigDecimal calculateOutstandingAmount(
            ParkingTicket ticket,
            Instant time) {

        if (ticket.isWithinExitGracePeriod(time)) {
            return BigDecimal.ZERO;
        }

        Duration duration = Duration.between(
                ticket.getEntryTime(), time);

        BigDecimal totalFee = pricingStrategy.calculateFee(
                ticket.getVehicle().getVehicleType(),
                duration
        );

        BigDecimal totalPaid = paymentRepository.getTotalPaidAmount(
                ticket.getId(),
                PaymentStatus.SUCCESS
        );

        return totalFee.subtract(totalPaid).max(BigDecimal.ZERO);
    }

    @Transactional(readOnly = true)
    public ParkingTicketResponse getTicket(Long ticketId) {

        ParkingTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        return ParkingTicketMapper.toResponse(ticket);
    }

    @Transactional(readOnly = true)
    public ParkingFeeResponse getParkingFee(Long ticketId) {

        ParkingTicket ticket = getActiveTicket(ticketId);

        Instant now = Instant.now();

        Duration duration = Duration.between(
                ticket.getEntryTime(),
                now
        );

        BigDecimal totalFee = pricingStrategy.calculateFee(
                ticket.getVehicle().getVehicleType(),
                duration
        );

        BigDecimal totalPaid = paymentRepository.getTotalPaidAmount(
                ticketId,
                PaymentStatus.SUCCESS
        );

        BigDecimal outstandingAmount =
                ticket.isWithinExitGracePeriod(now)
                        ? BigDecimal.ZERO
                        : totalFee.subtract(totalPaid).max(BigDecimal.ZERO);

        return new ParkingFeeResponse(
                ticketId,
                totalFee,
                totalPaid,
                outstandingAmount
        );
    }
}