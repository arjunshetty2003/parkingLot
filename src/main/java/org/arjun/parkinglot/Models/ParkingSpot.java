package org.arjun.parkinglot.Models;

import jakarta.persistence.*;
import org.arjun.parkinglot.Enums.SpotStatus;
import org.arjun.parkinglot.Enums.SpotType;
import org.arjun.parkinglot.Enums.VehicleType;

@Entity
@Table(name = "parkingspots")
public class ParkingSpot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false)
    private String spotNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SpotType spotType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SpotStatus spotStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "floor_id", nullable = false)
    private ParkingFloor parkingFloor;

    protected ParkingSpot() {
    }

    ParkingSpot(String spotNumber,
                SpotType spotType,
                ParkingFloor parkingFloor) {

        this.spotNumber = spotNumber;
        this.spotType = spotType;
        this.parkingFloor = parkingFloor;
        this.spotStatus = SpotStatus.AVAILABLE;
    }

    public boolean isAvailable() {
        return spotStatus == SpotStatus.AVAILABLE;
    }

    public boolean canFit(VehicleType vehicleType) {
        return switch (vehicleType) {
            case BIKE -> true;
            case CAR -> spotType == SpotType.MEDIUM
                    || spotType == SpotType.LARGE;
            case TRUCK -> spotType == SpotType.LARGE;
        };
    }

    public void occupy(VehicleType vehicleType) {

        if (!isAvailable()) {
            throw new IllegalStateException(
                    "Parking spot is unavailable"
            );
        }

        if (!canFit(vehicleType)) {
            throw new IllegalArgumentException(
                    "Vehicle is incompatible with parking spot"
            );
        }

        spotStatus = SpotStatus.OCCUPIED;
    }

    public void release() {
        if (spotStatus != SpotStatus.OCCUPIED) {
            throw new IllegalStateException(
                    "Spot is not occupied"
            );
        }

        spotStatus = SpotStatus.AVAILABLE;
    }

    public Long getId() {
        return id;
    }

    public String getSpotNumber() {
        return spotNumber;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public SpotStatus getSpotStatus() {
        return spotStatus;
    }

    public ParkingFloor getParkingFloor() {
        return parkingFloor;
    }
}