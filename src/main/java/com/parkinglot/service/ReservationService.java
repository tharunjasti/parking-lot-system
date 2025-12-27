package com.parkinglot.service;

import com.parkinglot.exception.ReservationException;
import com.parkinglot.model.*;
import com.parkinglot.util.IdGenerator;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class ReservationService {
    private final Map<String, Reservation> reservations;
    private static final double RESERVATION_FEE = 10.0;
    
    public ReservationService() {
        this.reservations = new ConcurrentHashMap<>();
    }
    
    public Reservation createReservation(Vehicle vehicle, SpotType spotType, 
                                        LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isAfter(endTime)) {
            throw new ReservationException("Invalid time range");
        }
        
        String reservationId = IdGenerator.generateReservationId();
        Reservation reservation = new Reservation(
            reservationId, vehicle, spotType, startTime, endTime, RESERVATION_FEE
        );
        
        reservations.put(reservationId, reservation);
        log.info("Created reservation: {}", reservationId);
        
        return reservation;
    }
    
    public Reservation getReservation(String reservationId) {
        return reservations.get(reservationId);
    }
    
    public void cancelReservation(String reservationId) {
        Reservation reservation = reservations.get(reservationId);
        if (reservation == null) {
            throw new ReservationException("Reservation not found");
        }
        
        reservation.cancel();
        log.info("Cancelled reservation: {}", reservationId);
    }
}
