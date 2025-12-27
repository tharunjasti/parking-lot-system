package com.parkinglot.strategy;

import com.parkinglot.model.*;
import java.util.List;
import java.util.Comparator;

public class SmallestFitStrategy implements ParkingStrategy {
    @Override
    public ParkingSpot findSpot(List<Floor> floors, VehicleType vehicleType, int entryFloor) {
        return floors.stream()
                .flatMap(floor -> floor.getSpots().stream())
                .filter(spot -> spot.canFitVehicle(vehicleType))
                .min(Comparator.comparingInt(spot -> spot.getType().getCapacity()))
                .orElse(null);
    }
}
