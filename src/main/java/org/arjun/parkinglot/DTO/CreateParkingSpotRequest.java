package org.arjun.parkinglot.DTO;

import org.arjun.parkinglot.Enums.SpotType;

public record CreateParkingSpotRequest(String spotNumber,
                                       SpotType spotType) {
}
