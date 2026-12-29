-- Unique floor number within a parking lot
ALTER TABLE parking_floors
    ADD CONSTRAINT uq_floor_number_per_lot
        UNIQUE (parking_lot_id, floor_number);

-- Unique spot number within a floor
ALTER TABLE parkingspots
    ADD CONSTRAINT uq_spot_number_per_floor
        UNIQUE (floor_id, spot_number);

-- Unique gate number within a parking lot
ALTER TABLE gates
    ADD CONSTRAINT uq_gate_number_per_lot
        UNIQUE (parking_lot_id, gate_number);

-- Only one active ticket per vehicle
CREATE UNIQUE INDEX uq_active_ticket_vehicle
    ON parking_tickets(vehicle_id)
    WHERE ticket_status = 'ACTIVE';

-- Only one active ticket per parking spot
CREATE UNIQUE INDEX uq_active_ticket_spot
    ON parking_tickets(parking_spot_id)
    WHERE ticket_status = 'ACTIVE';

-- Payment amount cannot be negative
ALTER TABLE payments
    ADD CONSTRAINT chk_payment_amount
        CHECK (amount >= 0);

-- Exit cannot occur before entry
ALTER TABLE parking_tickets
    ADD CONSTRAINT chk_ticket_exit_time
        CHECK (exit_time IS NULL OR exit_time >= entry_time);

-- Ticket status must agree with exit timestamp
ALTER TABLE parking_tickets
    ADD CONSTRAINT chk_ticket_status_consistency
        CHECK (
            (ticket_status = 'ACTIVE' AND exit_time IS NULL)
                OR
            (ticket_status = 'CLOSED' AND exit_time IS NOT NULL)
            );

-- No negative floor numbers
ALTER TABLE parking_floors
    ADD CONSTRAINT chk_floor_number
        CHECK (floor_number >= 0);