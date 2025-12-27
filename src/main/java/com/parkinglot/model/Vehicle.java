package com.parkinglot.model;

import lombok.Data;

@Data
public class Vehicle {
    private final String licensePlate;
    private final VehicleType type;
    private final String color;
    private final String ownerName;
    private final String ownerPhone;
    
    public Vehicle(String licensePlate, VehicleType type) {
        this(licensePlate, type, null, null, null);
    }
    
    public Vehicle(String licensePlate, VehicleType type, String color, String ownerName, String ownerPhone) {
        this.licensePlate = licensePlate;
        this.type = type;
        this.color = color;
        this.ownerName = ownerName;
        this.ownerPhone = ownerPhone;
    }
}
