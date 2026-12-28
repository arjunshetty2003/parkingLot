package org.arjun.parkinglot.Models;

import jakarta.persistence.*;
import org.arjun.parkinglot.Enums.SpotType;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "parking_floors")
public class ParkingFloor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int floorNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parking_lot_id", nullable = false)
    private ParkingLot parkingLot;

    @OneToMany(
            mappedBy = "parkingFloor",
            cascade = CascadeType.PERSIST
    )
    private List<ParkingSpot> spots = new ArrayList<>();

    protected ParkingFloor() {
    }

    ParkingFloor(int floorNumber, ParkingLot parkingLot) {
        this.floorNumber = floorNumber;
        this.parkingLot = parkingLot;
    }

    public ParkingSpot addSpot(String spotNumber,
                               SpotType spotType) {

        boolean exists = spots.stream()
                .anyMatch(spot ->
                        spot.getSpotNumber().equals(spotNumber));

        if (exists) {
            throw new IllegalArgumentException(
                    "Parking spot already exists"
            );
        }

        ParkingSpot spot = new ParkingSpot(
                spotNumber, spotType, this
        );

        spots.add(spot);

        return spot;
    }

    public Long getId() {
        return id;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public ParkingLot getParkingLot() {
        return parkingLot;
    }

    public List<ParkingSpot> getSpots() {
        return List.copyOf(spots);
    }
}