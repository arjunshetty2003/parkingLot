package org.arjun.parkinglot.Models;

import jakarta.persistence.*;
import org.arjun.parkinglot.Enums.TicketStatus;

import java.time.Instant;
import java.time.Duration;

@Entity
@Table(name = "parking_tickets")
public class ParkingTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parking_spot_id", nullable = false)
    private ParkingSpot parkingSpot;

    @Column(nullable = false)
    private Instant entryTime;

    private Instant exitTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus ticketStatus;

    private Instant exitGracePeriodUntil;

    protected ParkingTicket() {
    }

    public ParkingTicket(Vehicle vehicle,
                         ParkingSpot parkingSpot) {

        this.vehicle = vehicle;
        this.parkingSpot = parkingSpot;
        this.entryTime = Instant.now();
        this.ticketStatus = TicketStatus.ACTIVE;
    }

    public boolean isActive() {
        return ticketStatus == TicketStatus.ACTIVE;
    }

    public void close(Instant exitTime) {

        if (!isActive()) {
            throw new IllegalStateException(
                    "Ticket is already closed"
            );
        }

        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException(
                    "Exit time cannot precede entry time"
            );
        }

        this.exitTime = exitTime;
        this.ticketStatus = TicketStatus.CLOSED;
    }

    public Duration getParkingDuration() {

        Instant endTime = isActive()
                ? Instant.now()
                : exitTime;

        return Duration.between(entryTime, endTime);
    }

    public Long getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSpot getParkingSpot() {
        return parkingSpot;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public Instant getExitTime() {
        return exitTime;
    }

    public TicketStatus getTicketStatus() {
        return ticketStatus;
    }

    public void grantExitGracePeriod(Instant deadline) {

        if (!isActive()) {
            throw new IllegalStateException("Ticket is closed");
        }

        this.exitGracePeriodUntil = deadline;
    }

    public boolean isWithinExitGracePeriod(Instant time) {
        return exitGracePeriodUntil != null
                && !time.isAfter(exitGracePeriodUntil);
    }
}