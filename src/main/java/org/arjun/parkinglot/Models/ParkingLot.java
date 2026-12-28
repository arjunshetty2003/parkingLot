package org.arjun.parkinglot.Models;

import jakarta.persistence.*;
import org.arjun.parkinglot.Enums.GateType;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="parking_lots")
public class ParkingLot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @OneToMany(mappedBy = "parkingLot",
            cascade = CascadeType.PERSIST)
    private List<ParkingFloor> floors = new ArrayList<>();

    @OneToMany(mappedBy = "parkingLot",
            cascade = CascadeType.PERSIST)
    private List<Gate> gates = new ArrayList<>();

    protected ParkingLot() {
    }

    public ParkingLot(String name, String address) {
        this.name = name;
        this.address = address;
    }

    public ParkingFloor addFloor(int floorNumber) {

        boolean exists = floors.stream()
                .anyMatch(floor ->
                        floor.getFloorNumber() == floorNumber);

        if (exists) {
            throw new IllegalArgumentException(
                    "Floor already exists"
            );
        }

        ParkingFloor floor = new ParkingFloor(floorNumber, this);

        floors.add(floor);

        return floor;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public List<ParkingFloor> getFloors() {
        return List.copyOf(floors);
    }

    public Gate addGate(String gateNumber, GateType gateType) {

        boolean exists = gates.stream()
                .anyMatch(gate ->
                        gate.getGateNumber().equals(gateNumber));

        if (exists) {
            throw new IllegalArgumentException(
                    "Gate already exists"
            );
        }

        Gate gate = new Gate(gateNumber, gateType, this);

        gates.add(gate);

        return gate;
    }

    public List<Gate> getGates() {
        return List.copyOf(gates);
    }
}
