package org.arjun.parkinglot.Controllers;

import org.arjun.parkinglot.DTO.CheckoutRequest;
import org.arjun.parkinglot.DTO.ParkVehicleRequest;
import org.arjun.parkinglot.DTO.ParkingFeeResponse;
import org.arjun.parkinglot.DTO.ParkingTicketResponse;
import org.arjun.parkinglot.Services.ParkingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/parking")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @PostMapping("/entry")
    public ResponseEntity<ParkingTicketResponse> parkVehicle(@Valid
            @RequestBody ParkVehicleRequest request) {

        ParkingTicketResponse response = parkingService.parkVehicle(
                request.gateId(),
                request.registrationNumber(),
                request.vehicleType()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/tickets/{ticketId}")
    public ResponseEntity<ParkingTicketResponse> getTicket(
            @PathVariable @Positive Long ticketId) {

        return ResponseEntity.ok(
                parkingService.getTicket(ticketId)
        );
    }

    @GetMapping("/tickets/{ticketId}/fee")
    public ResponseEntity<ParkingFeeResponse> getParkingFee(
            @PathVariable @Positive Long ticketId) {

        return ResponseEntity.ok(
                parkingService.getParkingFee(ticketId)
        );
    }

    @PostMapping("/exit")
    public ResponseEntity<Void> checkout(@Valid @RequestBody CheckoutRequest request) {

        parkingService.checkout(
                request.ticketId(),
                request.exitGateId()
        );

        return ResponseEntity.noContent().build();
    }
}