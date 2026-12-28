package org.arjun.parkinglot.Models;

import jakarta.persistence.*;
import org.arjun.parkinglot.Enums.GateType;

@Entity
@Table(name = "gates")
public class Gate
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String gateNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GateType gateType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parking_lot_id", nullable = false)
    private ParkingLot parkingLot;

    @Column(nullable = false)
    private boolean operational;

    protected Gate() {
    }

    Gate(String gateNumber,
         GateType gateType,
         ParkingLot parkingLot) {

        this.gateNumber = gateNumber;
        this.gateType = gateType;
        this.parkingLot = parkingLot;
        this.operational = true;
    }

    public void enable() {
        operational = true;
    }

    public void disable() {
        operational = false;
    }

    public Long getId() {
        return id;
    }

    public String getGateNumber() {
        return gateNumber;
    }

    public GateType getGateType() {
        return gateType;
    }

    public ParkingLot getParkingLot() {
        return parkingLot;
    }

    public boolean isOperational() {
        return operational;
    }
}
