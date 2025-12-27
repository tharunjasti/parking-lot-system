#!/usr/bin/env python3
import os

test_dir = "src/test/java/com/parkinglot"
os.makedirs(test_dir, exist_ok=True)

# Main integration test
with open(f"{test_dir}/ParkingLotTest.java", "w") as f:
    f.write("""package com.parkinglot;

import com.parkinglot.exception.SpotNotFoundException;
import com.parkinglot.model.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

class ParkingLotTest {
    private ParkingLot parkingLot;
    
    @BeforeEach
    void setUp() {
        parkingLot = ParkingLot.getInstance("Test Parking", 2);
        parkingLot.addParkingSpot(0, SpotType.COMPACT, 10);
        parkingLot.addParkingSpot(0, SpotType.LARGE, 5);
        parkingLot.addParkingSpot(1, SpotType.MOTORCYCLE, 10);
    }
    
    @Test
    @DisplayName("Should park vehicle successfully")
    void shouldParkVehicle() {
        Vehicle car = new Vehicle("ABC-123", VehicleType.CAR);
        Ticket ticket = parkingLot.parkVehicle(car, 0);
        
        assertThat(ticket).isNotNull();
        assertThat(ticket.getTicketId()).startsWith("TKT-");
        assertThat(ticket.getVehicle()).isEqualTo(car);
        assertThat(ticket.getSpot().isAvailable()).isFalse();
    }
    
    @Test
    @DisplayName("Should throw exception when no spots available")
    void shouldThrowWhenNoSpots() {
        // Fill all compact spots
        for (int i = 0; i < 10; i++) {
            Vehicle car = new Vehicle("CAR-" + i, VehicleType.CAR);
            parkingLot.parkVehicle(car, 0);
        }
        
        // Next car should fail
        Vehicle car = new Vehicle("CAR-99", VehicleType.CAR);
        assertThatThrownBy(() -> parkingLot.parkVehicle(car, 0))
                .isInstanceOf(SpotNotFoundException.class);
    }
    
    @Test
    @DisplayName("Should process payment and exit")
    void shouldProcessPaymentAndExit() {
        Vehicle car = new Vehicle("XYZ-789", VehicleType.CAR);
        Ticket ticket = parkingLot.parkVehicle(car, 0);
        
        Payment payment = parkingLot.exitVehicle(ticket.getTicketId(), PaymentMethod.CREDIT_CARD);
        
        assertThat(payment).isNotNull();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(ticket.getSpot().isAvailable()).isTrue();
    }
    
    @Test
    @DisplayName("Should track occupancy correctly")
    void shouldTrackOccupancy() {
        var stats1 = parkingLot.getOccupancyStats();
        int initialAvailable = (int) stats1.get("availableSpots");
        
        Vehicle car = new Vehicle("TEST-1", VehicleType.CAR);
        parkingLot.parkVehicle(car, 0);
        
        var stats2 = parkingLot.getOccupancyStats();
        int afterParking = (int) stats2.get("availableSpots");
        
        assertThat(afterParking).isEqualTo(initialAvailable - 1);
    }
}
""")

# Strategy pattern tests
with open(f"{test_dir}/ParkingStrategyTest.java", "w") as f:
    f.write("""package com.parkinglot;

import com.parkinglot.model.*;
import com.parkinglot.strategy.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

class ParkingStrategyTest {
    private List<Floor> floors;
    
    @BeforeEach
    void setUp() {
        Floor floor0 = new Floor(0);
        Floor floor1 = new Floor(1);
        
        // Floor 0: 5 compact spots
        for (int i = 1; i <= 5; i++) {
            ParkingSpot spot = new ParkingSpot("F0-S" + i, SpotType.COMPACT, 0, i);
            floor0.addSpot(spot);
        }
        
        // Floor 1: 5 compact spots
        for (int i = 1; i <= 5; i++) {
            ParkingSpot spot = new ParkingSpot("F1-S" + i, SpotType.COMPACT, 1, i);
            floor1.addSpot(spot);
        }
        
        floors = Arrays.asList(floor0, floor1);
    }
    
    @Test
    @DisplayName("NearestFloorStrategy should prefer entry floor")
    void shouldPreferEntryFloor() {
        ParkingStrategy strategy = new NearestFloorStrategy();
        ParkingSpot spot = strategy.findSpot(floors, VehicleType.CAR, 1);
        
        assertThat(spot).isNotNull();
        assertThat(spot.getFloor()).isEqualTo(1);
    }
    
    @Test
    @DisplayName("SmallestFitStrategy should find smallest suitable spot")
    void shouldFindSmallestFit() {
        ParkingStrategy strategy = new SmallestFitStrategy();
        ParkingSpot spot = strategy.findSpot(floors, VehicleType.CAR, 0);
        
        assertThat(spot).isNotNull();
        assertThat(spot.getType()).isEqualTo(SpotType.COMPACT);
    }
}
""")

# Concurrency test
with open(f"{test_dir}/ConcurrencyTest.java", "w") as f:
    f.write("""package com.parkinglot;

import com.parkinglot.model.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

class ConcurrencyTest {
    
    @Test
    @DisplayName("Should handle concurrent parking requests")
    void shouldHandleConcurrentParking() throws InterruptedException {
        ParkingLot parkingLot = ParkingLot.getInstance("Concurrent Test", 1);
        parkingLot.addParkingSpot(0, SpotType.COMPACT, 10);
        
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<Ticket>> futures = new ArrayList<>();
        
        // Submit 20 parking requests concurrently
        for (int i = 0; i < threadCount; i++) {
            final int id = i;
            Future<Ticket> future = executor.submit(() -> {
                Vehicle car = new Vehicle("CAR-" + id, VehicleType.CAR);
                return parkingLot.parkVehicle(car, 0);
            });
            futures.add(future);
        }
        
        // Count successful parkings
        int successCount = 0;
        for (Future<Ticket> future : futures) {
            try {
                Ticket ticket = future.get();
                if (ticket != null) {
                    successCount++;
                }
            } catch (Exception e) {
                // Expected for spots beyond capacity
            }
        }
        
        executor.shutdown();
        
        // Should park exactly 10 cars (capacity limit)
        assertThat(successCount).isEqualTo(10);
    }
}
""")

print("Created 3 test files")
