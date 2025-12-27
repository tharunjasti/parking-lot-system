package com.parkinglot;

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
