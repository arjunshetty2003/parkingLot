package org.arjun.parkinglot;

import org.arjun.parkinglot.Controllers.PaymentController;
import org.arjun.parkinglot.Enums.*;
import org.arjun.parkinglot.Exceptions.*;
import org.arjun.parkinglot.Models.*;
import org.arjun.parkinglot.Repositories.ParkingLotRepository;
import org.arjun.parkinglot.Services.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Run with -Dparking.test.port=<isolated PostgreSQL port>. Never inherit the application URL.
@EnabledIfSystemProperty(named = "parking.test.port", matches = "[0-9]{1,5}")
class ParkingLotApplicationTests {
    private PaymentService payments;
    private JdbcTemplate jdbc;

    @Test
    void expiredAttemptsCommitOnConflictRetryAndUnpaidCheckout() throws Exception {
        String port = System.getProperty("parking.test.port");
        // Boot 4's SpringExtension requires Jupiter 6. Start the real context directly on Jupiter 5.
        try (var context = new SpringApplicationBuilder(ParkingLotApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.datasource.url=jdbc:postgresql://127.0.0.1:" + port + "/parking_test",
                        "--spring.datasource.username=" + System.getProperty("user.name"),
                        "--spring.datasource.password=", "--spring.jpa.show-sql=false")) {
            payments = context.getBean(PaymentService.class);
            jdbc = context.getBean(JdbcTemplate.class);
            verifyTransactions(context.getBean(ParkingLotRepository.class), context.getBean(ParkingService.class),
                    context.getBean(PaymentController.class), context.getBean(GlobalExceptionHandler.class));
        }
    }

    // Each service call owns its transaction. A test-level rollback would hide commit bugs.
    private void verifyTransactions(ParkingLotRepository lots, ParkingService parking,
                                    PaymentController controller, GlobalExceptionHandler advice) throws Exception {
        ParkingLot lot = new ParkingLot("Test", "Test");
        lot.addFloor(1).addSpot("A", SpotType.MEDIUM);
        Gate entry = lot.addGate("IN", GateType.ENTRY);
        Gate exit = lot.addGate("OUT", GateType.EXIT);
        lots.save(lot);
        Long ticket = parking.parkVehicle(entry.getId(), UUID.randomUUID().toString(), VehicleType.CAR).ticketId();

        Long first = expiredAttempt(ticket);
        MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(advice).build()
                .perform(post("/api/v1/payments/{id}/confirm", first))
                .andExpect(status().isConflict());
        assertFailed(first);

        Long second = expiredAttempt(ticket);
        assertThrows(PaymentRequiredException.class, () -> parking.checkout(ticket, exit.getId()));
        assertFailed(second);

        Long third = expiredAttempt(ticket);
        jdbc.update("update parking_tickets set entry_time = now() - interval '61 minutes' where id = ?", ticket);
        var retry = payments.initiatePayment(ticket, PaymentMethod.UPI);
        assertFailed(third);
        assertEquals(0, BigDecimal.valueOf(80).compareTo(retry.amount()));
        payments.confirmPayment(retry.paymentId());
        payments.confirmPayment(retry.paymentId());
        parking.checkout(ticket, exit.getId());
        assertEquals(TicketStatus.CLOSED, parking.getTicket(ticket).ticketStatus());
    }

    private Long expiredAttempt(Long ticket) {
        Long id = payments.initiatePayment(ticket, PaymentMethod.CARD).paymentId();
        jdbc.update("update payments set expires_at = now() - interval '1 second' where id = ?", id);
        return id;
    }

    private void assertFailed(Long id) {
        assertEquals("FAILED", jdbc.queryForObject(
                "select payment_status from payments where id = ? and completed_at is not null", String.class, id));
    }
}
