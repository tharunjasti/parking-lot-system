package com.parkinglot.model;

/**
 * Types of vehicles supported by the parking lot.
 */
public enum VehicleType {
    MOTORCYCLE(1),
    CAR(2),
    SUV(3),
    TRUCK(4),
    ELECTRIC_CAR(2);
    
    private final int size;
    
    VehicleType(int size) {
        this.size = size;
    }
    
    public int getSize() {
        return size;
    }
}
