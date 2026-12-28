package org.arjun.parkinglot.DTO;

import java.time.Instant;

public record ErrorResponse(int status,
                            String message,
                            Instant timestamp) {
}
