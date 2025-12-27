package com.parkinglot.model;

import lombok.Getter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Getter
public class Floor {
    private final int floorNumber;
    private final List<ParkingSpot> spots;
    private final AtomicInteger availableSpots;
    
    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.spots = new ArrayList<>();
        this.availableSpots = new AtomicInteger(0);
    }
    
    public void addSpot(ParkingSpot spot) {
        if (spot.getFloor() != floorNumber) {
            throw new IllegalArgumentException("Spot floor mismatch");
        }
        spots.add(spot);
        if (spot.isAvailable()) {
            availableSpots.incrementAndGet();
        }
    }
    
    public ParkingSpot findAvailableSpot(VehicleType vehicleType) {
        return spots.stream()
                .filter(spot -> spot.canFitVehicle(vehicleType))
                .findFirst()
                .orElse(null);
    }
    
    public int getTotalAvailableSpots() {
        return (int) spots.stream().filter(ParkingSpot::isAvailable).count();
    }
}
