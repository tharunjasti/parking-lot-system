package com.parkinglot.model;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Getter
public class ParkingSpot {
    private final String spotId;
    private final SpotType type;
    private final int floor;
    private final int number;
    private Vehicle currentVehicle;
    private boolean available;
    private final ReentrantLock lock;
    
    public ParkingSpot(String spotId, SpotType type, int floor, int number) {
        this.spotId = spotId;
        this.type = type;
        this.floor = floor;
        this.number = number;
        this.available = true;
        this.lock = new ReentrantLock(true);
    }
    
    public boolean canFitVehicle(VehicleType vehicleType) {
        return available && type.canFit(vehicleType);
    }
    
    public boolean assignVehicle(Vehicle vehicle) {
        lock.lock();
        try {
            if (!available) {
                return false;
            }
            if (!type.canFit(vehicle.getType())) {
                log.warn("Vehicle {} cannot fit in spot {}", vehicle.getType(), spotId);
                return false;
            }
            this.currentVehicle = vehicle;
            this.available = false;
            log.info("Assigned {} to spot {}", vehicle.getLicensePlate(), spotId);
            return true;
        } finally {
            lock.unlock();
        }
    }
    
    public Vehicle removeVehicle() {
        lock.lock();
        try {
            if (available) {
                return null;
            }
            Vehicle vehicle = this.currentVehicle;
            this.currentVehicle = null;
            this.available = true;
            log.info("Removed {} from spot {}", vehicle.getLicensePlate(), spotId);
            return vehicle;
        } finally {
            lock.unlock();
        }
    }
}
