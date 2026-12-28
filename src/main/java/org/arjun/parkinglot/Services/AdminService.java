package org.arjun.parkinglot.Services;

import jakarta.transaction.Transactional;
import org.arjun.parkinglot.DTO.*;
import org.arjun.parkinglot.Exceptions.ResourceNotFoundException;
import org.arjun.parkinglot.Models.Gate;
import org.arjun.parkinglot.Models.ParkingFloor;
import org.arjun.parkinglot.Models.ParkingLot;
import org.arjun.parkinglot.Models.ParkingSpot;
import org.arjun.parkinglot.Repositories.GateRepository;
import org.arjun.parkinglot.Repositories.ParkingFloorRepository;
import org.arjun.parkinglot.Repositories.ParkingLotRepository;
import org.arjun.parkinglot.Repositories.ParkingSpotRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

@Service
public class AdminService {
    private final ParkingLotRepository lotRepository;
    private final ParkingFloorRepository floorRepository;
    private final ParkingSpotRepository spotRepository;
    private final GateRepository gateRepository;

    public AdminService(
            ParkingLotRepository lotRepository,
            ParkingFloorRepository floorRepository,
            ParkingSpotRepository spotRepository,
            GateRepository gateRepository) {

        this.lotRepository = lotRepository;
        this.floorRepository = floorRepository;
        this.spotRepository = spotRepository;
        this.gateRepository = gateRepository;
    }

    @Transactional
    public ResourceCreatedResponse createParkingLot(
            CreateParkingLotRequest request) {

        ParkingLot lot = new ParkingLot(
                request.name(),
                request.address()
        );

        lotRepository.save(lot);

        return new ResourceCreatedResponse(lot.getId());
    }

    @Transactional
    public ResourceCreatedResponse addFloor(
            Long lotId,
            CreateParkingFloorRequest request) {

        ParkingLot lot = lotRepository.findById(lotId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parking lot not found"));

        ParkingFloor floor = lot.addFloor(
                request.floorNumber()
        );

        floorRepository.save(floor);

        return new ResourceCreatedResponse(floor.getId());
    }

    @Transactional
    public ResourceCreatedResponse addSpot(
            Long floorId,
            CreateParkingSpotRequest request) {

        ParkingFloor floor = floorRepository.findById(floorId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parking floor not found"));

        ParkingSpot spot = floor.addSpot(
                request.spotNumber(),
                request.spotType()
        );

        spotRepository.save(spot);

        return new ResourceCreatedResponse(spot.getId());
    }

    @Transactional
    public ResourceCreatedResponse addGate(
            Long lotId,
            CreateGateRequest request) {

        ParkingLot lot = lotRepository.findById(lotId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parking lot not found"));

        Gate gate = lot.addGate(
                request.gateNumber(),
                request.gateType()
        );

        gateRepository.save(gate);

        return new ResourceCreatedResponse(gate.getId());
    }
}
