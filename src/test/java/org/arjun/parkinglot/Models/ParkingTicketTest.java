package org.arjun.parkinglot.Models;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ParkingTicketTest {
    private final ParkingTicket ticket = new ParkingTicket(null, null);

    @Test
    void closeFreezesDurationAndPreventsFurtherChanges() {
        Instant entry = ticket.getEntryTime();
        assertThrows(IllegalArgumentException.class, () -> ticket.close(entry.minusNanos(1)));
        assertTrue(ticket.isActive());
        ticket.close(entry.plusSeconds(90));
        assertFalse(ticket.isActive());
        assertEquals(Duration.ofSeconds(90), ticket.getParkingDuration());
        assertThrows(IllegalStateException.class, () -> ticket.close(entry));
        assertThrows(IllegalStateException.class, () -> ticket.grantExitGracePeriod(entry));
    }

    @Test
    void graceIncludesDeadline() {
        Instant deadline = ticket.getEntryTime().plusSeconds(900);
        assertFalse(ticket.isWithinExitGracePeriod(deadline));
        ticket.grantExitGracePeriod(deadline);
        assertTrue(ticket.isWithinExitGracePeriod(deadline));
        assertFalse(ticket.isWithinExitGracePeriod(deadline.plusNanos(1)));
    }
}
