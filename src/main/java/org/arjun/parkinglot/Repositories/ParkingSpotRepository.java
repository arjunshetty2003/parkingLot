package org.arjun.parkinglot.Repositories;

import org.arjun.parkinglot.Enums.SpotStatus;
import org.arjun.parkinglot.Models.ParkingSpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {
    List<ParkingSpot> findByParkingFloorParkingLotIdAndSpotStatus(
            Long parkingLotId,
            SpotStatus spotStatus
    );

    @Query(value = """
            SELECT ps.*
            FROM parkingspots ps
            JOIN parking_floors pf
                ON ps.floor_id = pf.id
            WHERE pf.parking_lot_id = :parkingLotId
              AND ps.spot_status = 'AVAILABLE'
              AND (
                  :vehicleType = 'BIKE'
                  OR (:vehicleType = 'CAR'
                      AND ps.spot_type IN ('MEDIUM', 'LARGE'))
                  OR (:vehicleType = 'TRUCK'
                      AND ps.spot_type = 'LARGE')
              )
            ORDER BY
                CASE ps.spot_type
                    WHEN 'SMALL' THEN 1
                    WHEN 'MEDIUM' THEN 2
                    WHEN 'LARGE' THEN 3
                END,
                ps.id
            LIMIT 1
            FOR UPDATE OF ps SKIP LOCKED
            """, nativeQuery = true)
    Optional<ParkingSpot> findAndLockBestAvailableSpot(
            @Param("parkingLotId") Long parkingLotId,
            @Param("vehicleType") String vehicleType
    );

    @Query(value = """
        SELECT ps.*
        FROM parkingspots ps
        JOIN parking_floors pf
            ON ps.floor_id = pf.id
        WHERE pf.parking_lot_id = :parkingLotId
          AND ps.spot_status = 'AVAILABLE'
          AND (
              :vehicleType = 'BIKE'
              OR (:vehicleType = 'CAR'
                  AND ps.spot_type IN ('MEDIUM', 'LARGE'))
              OR (:vehicleType = 'TRUCK'
                  AND ps.spot_type = 'LARGE')
          )
        ORDER BY ps.id
        LIMIT 1
        FOR UPDATE OF ps SKIP LOCKED
        """, nativeQuery = true)
    Optional<ParkingSpot> findAndLockFirstAvailableSpot(
            @Param("parkingLotId") Long parkingLotId,
            @Param("vehicleType") String vehicleType
    );
}
