#!/usr/bin/env python3
import os

# Create exception classes
exc_dir = "src/main/java/com/parkinglot/exception"
os.makedirs(exc_dir, exist_ok=True)

with open(f"{exc_dir}/ParkingLotException.java", "w") as f:
    f.write("""package com.parkinglot.exception;

public class ParkingLotException extends RuntimeException {
    public ParkingLotException(String message) {
        super(message);
    }
    
    public ParkingLotException(String message, Throwable cause) {
        super(message, cause);
    }
}
""")

with open(f"{exc_dir}/SpotNotFoundException.java", "w") as f:
    f.write("""package com.parkinglot.exception;

public class SpotNotFoundException extends ParkingLotException {
    public SpotNotFoundException(String message) {
        super(message);
    }
}
""")

with open(f"{exc_dir}/ReservationException.java", "w") as f:
    f.write("""package com.parkinglot.exception;

public class ReservationException extends ParkingLotException {
    public ReservationException(String message) {
        super(message);
    }
}
""")

with open(f"{exc_dir}/PaymentException.java", "w") as f:
    f.write("""package com.parkinglot.exception;

public class PaymentException extends ParkingLotException {
    public PaymentException(String message) {
        super(message);
    }
}
""")

# Create utility classes
util_dir = "src/main/java/com/parkinglot/util"
os.makedirs(util_dir, exist_ok=True)

with open(f"{util_dir}/IdGenerator.java", "w") as f:
    f.write("""package com.parkinglot.util;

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
""")

with open(f"{util_dir}/DateTimeUtil.java", "w") as f:
    f.write("""package com.parkinglot.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeUtil {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public static String format(LocalDateTime dateTime) {
        return dateTime.format(FORMATTER);
    }
    
    public static boolean isWeekend(LocalDateTime dateTime) {
        int dayOfWeek = dateTime.getDayOfWeek().getValue();
        return dayOfWeek == 6 || dayOfWeek == 7; // Saturday or Sunday
    }
}
""")

print("Created 4 exception files and 2 utility files")
