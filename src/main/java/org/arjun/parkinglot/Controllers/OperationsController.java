package org.arjun.parkinglot.Controllers;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.arjun.parkinglot.DTO.LotOverview;
import org.arjun.parkinglot.DTO.ParkingTicketResponse;
import org.arjun.parkinglot.Services.OperationsService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/operations")
public class OperationsController {
    private final OperationsService operations;

    public OperationsController(OperationsService operations) {
        this.operations = operations;
    }

    @GetMapping("/lots")
    public List<LotOverview> lots() {
        return operations.lots();
    }

    @GetMapping("/lots/{id}/tickets")
    public List<ParkingTicketResponse> tickets(@PathVariable @Positive Long id,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page) {
        return operations.tickets(id, page);
    }

    @GetMapping("/tickets/{id}")
    public OperationsService.TicketContext context(@PathVariable @Positive Long id) {
        return operations.context(id);
    }
}
