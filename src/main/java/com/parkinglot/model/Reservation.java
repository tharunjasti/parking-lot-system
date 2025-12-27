package com.parkinglot.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Reservation {
    private final String reservationId;
    private final Vehicle vehicle;
    private final SpotType spotType;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private ParkingSpot assignedSpot;
    private ReservationStatus status;
    private final double reservationFee;
    
    public Reservation(String reservationId, Vehicle vehicle, SpotType spotType,
                      LocalDateTime startTime, LocalDateTime endTime, double reservationFee) {
        this.reservationId = reservationId;
        this.vehicle = vehicle;
        this.spotType = spotType;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reservationFee = reservationFee;
        this.status = ReservationStatus.PENDING;
    }
    
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return status == ReservationStatus.ACTIVE && now.isAfter(startTime) && now.isBefore(endTime);
    }
    
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(endTime);
    }
    
    public void assignSpot(ParkingSpot spot) {
        this.assignedSpot = spot;
        this.status = ReservationStatus.CONFIRMED;
    }

    public void activate() {

    }

    public void cancel() {
    }
}
