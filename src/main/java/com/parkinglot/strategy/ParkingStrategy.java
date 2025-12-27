package com.parkinglot.strategy;

import com.parkinglot.model.Floor;
import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.VehicleType;
import java.util.List;

public interface ParkingStrategy {
    ParkingSpot findSpot(List<Floor> floors, VehicleType vehicleType, int entryFloor);
}
