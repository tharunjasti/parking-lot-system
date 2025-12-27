package com.parkinglot.util;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {
    private static final AtomicLong ticketCounter = new AtomicLong(1);
    private static final AtomicLong paymentCounter = new AtomicLong(1);
    private static final AtomicLong reservationCounter = new AtomicLong(1);
    
    public static String generateTicketId() {
        return "TKT-" + String.format("%06d", ticketCounter.getAndIncrement());
    }
    
    public static String generatePaymentId() {
        return "PAY-" + String.format("%06d", paymentCounter.getAndIncrement());
    }
    
    public static String generateReservationId() {
        return "RES-" + String.format("%06d", reservationCounter.getAndIncrement());
    }
    
    public static String generateSpotId(int floor, int number) {
        return String.format("F%d-S%03d", floor, number);
    }
}
