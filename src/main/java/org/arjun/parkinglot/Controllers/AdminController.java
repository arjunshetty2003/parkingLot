package org.arjun.parkinglot.Controllers;

import org.arjun.parkinglot.DTO.*;
import org.arjun.parkinglot.Services.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/lots")
    public ResponseEntity<ResourceCreatedResponse> createParkingLot(
            @RequestBody CreateParkingLotRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.createParkingLot(request));
    }

    @PostMapping("/lots/{lotId}/floors")
    public ResponseEntity<ResourceCreatedResponse> addFloor(
            @PathVariable Long lotId,
            @RequestBody CreateParkingFloorRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.addFloor(lotId, request));
    }

    @PostMapping("/floors/{floorId}/spots")
    public ResponseEntity<ResourceCreatedResponse> addSpot(
            @PathVariable Long floorId,
            @RequestBody CreateParkingSpotRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.addSpot(floorId, request));
    }

    @PostMapping("/lots/{lotId}/gates")
    public ResponseEntity<ResourceCreatedResponse> addGate(
            @PathVariable Long lotId,
            @RequestBody CreateGateRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.addGate(lotId, request));
    }
}