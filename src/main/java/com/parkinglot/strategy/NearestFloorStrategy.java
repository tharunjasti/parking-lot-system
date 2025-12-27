package com.parkinglot.strategy;

import com.parkinglot.model.Floor;
import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.VehicleType;
import java.util.List;

public class NearestFloorStrategy implements ParkingStrategy {
    @Override
    public ParkingSpot findSpot(List<Floor> floors, VehicleType vehicleType, int entryFloor) {
        if (entryFloor >= 0 && entryFloor < floors.size()) {
            ParkingSpot spot = floors.get(entryFloor).findAvailableSpot(vehicleType);
            if (spot != null) return spot;
        }
        
        for (int i = 1; i < floors.size(); i++) {
            if (entryFloor + i < floors.size()) {
                ParkingSpot spot = floors.get(entryFloor + i).findAvailableSpot(vehicleType);
                if (spot != null) return spot;
            }
            if (entryFloor - i >= 0) {
                ParkingSpot spot = floors.get(entryFloor - i).findAvailableSpot(vehicleType);
                if (spot != null) return spot;
            }
        }
        return null;
    }
}
