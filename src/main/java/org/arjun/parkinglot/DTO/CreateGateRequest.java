package org.arjun.parkinglot.DTO;

import org.arjun.parkinglot.Enums.GateType;

public record CreateGateRequest(String gateNumber,
                                GateType gateType) {
}
