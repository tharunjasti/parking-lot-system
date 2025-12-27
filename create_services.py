#!/usr/bin/env python3
import os

# Create payment directory
payment_dir = "src/main/java/com/parkinglot/payment"
os.makedirs(payment_dir, exist_ok=True)

# PricingStrategy interface
with open(f"{payment_dir}/PricingStrategy.java", "w") as f:
    f.write("""package com.parkinglot.payment;

import com.parkinglot.model.Ticket;

public interface PricingStrategy {
    double calculateFee(Ticket ticket);
}
""")

# HourlyPricingStrategy
with open(f"{payment_dir}/HourlyPricingStrategy.java", "w") as f:
    f.write("""package com.parkinglot.payment;

import com.parkinglot.model.Ticket;
import com.parkinglot.util.DateTimeUtil;

public class HourlyPricingStrategy implements PricingStrategy {
    private static final int GRACE_PERIOD_MINUTES = 15;
    private static final double DAILY_MAX = 100.0;
    private static final double WEEKEND_MULTIPLIER = 1.5;
    
    @Override
    public double calculateFee(Ticket ticket) {
        long minutes = ticket.getParkingDurationMinutes();
        
        // Grace period
        if (minutes <= GRACE_PERIOD_MINUTES) {
            return 0.0;
        }
        
        // Calculate hours (round up)
        long hours = ((minutes - GRACE_PERIOD_MINUTES) / 60) + 1;
        
        // Base fee from spot type
        double baseFee = ticket.getSpot().getType().getHourlyRate();
        double totalFee = hours * baseFee;
        
        // Apply daily cap
        totalFee = Math.min(totalFee, DAILY_MAX);
        
        // Weekend surcharge
        if (DateTimeUtil.isWeekend(ticket.getEntryTime())) {
            totalFee *= WEEKEND_MULTIPLIER;
        }
        
        return totalFee;
    }
}
""")

# Create service directory
service_dir = "src/main/java/com/parkinglot/service"
os.makedirs(service_dir, exist_ok=True)

# PaymentService
with open(f"{service_dir}/PaymentService.java", "w") as f:
    f.write("""package com.parkinglot.service;

import com.parkinglot.exception.PaymentException;
import com.parkinglot.model.*;
import com.parkinglot.payment.PricingStrategy;
import com.parkinglot.util.IdGenerator;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class PaymentService {
    private final PricingStrategy pricingStrategy;
    private final Map<String, Payment> payments;
    
    public PaymentService(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
        this.payments = new ConcurrentHashMap<>();
    }
    
    public double calculateFee(Ticket ticket) {
        return pricingStrategy.calculateFee(ticket);
    }
    
    public Payment processPayment(Ticket ticket, PaymentMethod method) {
        if (ticket.getPaymentStatus() == PaymentStatus.PAID) {
            throw new PaymentException("Ticket already paid");
        }
        
        double amount = calculateFee(ticket);
        String paymentId = IdGenerator.generatePaymentId();
        Payment payment = new Payment(paymentId, ticket, amount, method);
        
        // Simulate payment processing
        String transactionRef = "TXN-" + System.currentTimeMillis();
        payment.markSuccessful(transactionRef);
        
        payments.put(paymentId, payment);
        log.info("Payment processed: {} for ${}", paymentId, amount);
        
        return payment;
    }
    
    public Payment getPayment(String paymentId) {
        return payments.get(paymentId);
    }
}
""")

# ReservationService
with open(f"{service_dir}/ReservationService.java", "w") as f:
    f.write("""package com.parkinglot.service;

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
""")

print("Created 2 payment files and 2 service files")
