package com.parkinglot.model;

/**
 * Types of parking spots available.
 */
public enum SpotType {
    MOTORCYCLE(1, 10.0),
    COMPACT(2, 20.0),
    LARGE(4, 30.0),
    HANDICAPPED(2, 15.0),
    ELECTRIC(2, 25.0);
    
    private final int capacity;
    private final double hourlyRate;
    
    SpotType(int capacity, double hourlyRate) {
        this.capacity = capacity;
        this.hourlyRate = hourlyRate;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public double getHourlyRate() {
        return hourlyRate;
    }
    
    /**
     * Check if this spot can fit a vehicle type.
     */
    public boolean canFit(VehicleType vehicleType) {
        if (vehicleType == VehicleType.MOTORCYCLE) {
            return true; // Motorcycles can park anywhere
        }
        if (vehicleType == VehicleType.ELECTRIC_CAR) {
            return this == ELECTRIC || this == COMPACT || this == LARGE || this == HANDICAPPED;
        }
        if (vehicleType == VehicleType.CAR) {
            return this == COMPACT || this == LARGE || this == HANDICAPPED;
        }
        if (vehicleType == VehicleType.SUV || vehicleType == VehicleType.TRUCK) {
            return this == LARGE;
        }
        return false;
    }
}
