package org.arjun.parkinglot.DTO;

import org.arjun.parkinglot.Enums.GateType;
import java.util.List;

public record LotOverview(Long id, String name, String address, List<GateInfo> gates, List<FloorInfo> floors) {
    public record GateInfo(Long id, String number, GateType type, boolean operational) {}
    public record FloorInfo(Long id, int number, long available, long occupied, long total) {}
}
