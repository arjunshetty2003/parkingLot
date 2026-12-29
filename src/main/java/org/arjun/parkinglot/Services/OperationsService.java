package org.arjun.parkinglot.Services;

import org.arjun.parkinglot.DTO.LotOverview;
import org.arjun.parkinglot.DTO.ParkingTicketResponse;
import org.arjun.parkinglot.Enums.SpotStatus;
import org.arjun.parkinglot.Exceptions.ResourceNotFoundException;
import org.arjun.parkinglot.Mappers.ParkingTicketMapper;
import org.arjun.parkinglot.Models.ParkingSpot;
import org.arjun.parkinglot.Models.Payment;
import org.arjun.parkinglot.Repositories.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OperationsService {
    private final ParkingLotRepository lots;
    private final ParkingTicketRepository tickets;
    private final PaymentRepository payments;

    public OperationsService(ParkingLotRepository lots, ParkingTicketRepository tickets, PaymentRepository payments) {
        this.lots = lots;
        this.tickets = tickets;
        this.payments = payments;
    }

    public List<LotOverview> lots() {
        return lots.findAll(Sort.by("id")).stream().map(lot -> new LotOverview(
                lot.getId(), lot.getName(), lot.getAddress(),
                lot.getGates().stream().map(g -> new LotOverview.GateInfo(
                        g.getId(), g.getGateNumber(), g.getGateType(), g.isOperational())).toList(),
                lot.getFloors().stream().map(f -> {
                    var spots = f.getSpots();
                    return new LotOverview.FloorInfo(f.getId(), f.getFloorNumber(),
                            spots.stream().filter(ParkingSpot::isAvailable).count(),
                            spots.stream().filter(s -> s.getSpotStatus() == SpotStatus.OCCUPIED).count(),
                            spots.size());
                }).toList())).toList();
    }

    public List<ParkingTicketResponse> tickets(Long lotId, int page) {
        return tickets.findByParkingSpotParkingFloorParkingLotIdOrderByIdDesc(lotId, PageRequest.of(page, 20))
                .stream().map(ParkingTicketMapper::toResponse).toList();
    }

    public record TicketContext(Long lotId, Long paymentId) {}

    public TicketContext context(Long ticketId) {
        var ticket = tickets.findById(ticketId).orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        return new TicketContext(ticket.getParkingSpot().getParkingFloor().getParkingLot().getId(),
                payments.findFirstByTicketIdOrderByIdDesc(ticketId).map(Payment::getId).orElse(null));
    }
}
