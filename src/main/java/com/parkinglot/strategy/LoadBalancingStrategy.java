package com.parkinglot.strategy;

import com.parkinglot.model.Floor;
import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.VehicleType;
import java.util.List;
import java.util.Comparator;

public class LoadBalancingStrategy implements ParkingStrategy {
    @Override
    public ParkingSpot findSpot(List<Floor> floors, VehicleType vehicleType, int entryFloor) {
        return floors.stream()
                .max(Comparator.comparingInt(Floor::getTotalAvailableSpots))
                .flatMap(floor -> floor.getSpots().stream()
                        .filter(spot -> spot.canFitVehicle(vehicleType))
                        .findFirst())
                .orElse(null);
    }
}
