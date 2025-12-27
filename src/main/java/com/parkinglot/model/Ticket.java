package com.parkinglot.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.Duration;

@Data
public class Ticket {
    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSpot spot;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private PaymentStatus paymentStatus;
    private double amountPaid;
    
    public Ticket(String ticketId, Vehicle vehicle, ParkingSpot spot) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = LocalDateTime.now();
        this.paymentStatus = PaymentStatus.PENDING;
        this.amountPaid = 0.0;
    }
    
    public long getParkingDurationMinutes() {
        LocalDateTime end = exitTime != null ? exitTime : LocalDateTime.now();
        return Duration.between(entryTime, end).toMinutes();
    }
    
    public void markPaid(double amount) {
        this.amountPaid = amount;
        this.paymentStatus = PaymentStatus.PAID;
        this.exitTime = LocalDateTime.now();
    }
}
