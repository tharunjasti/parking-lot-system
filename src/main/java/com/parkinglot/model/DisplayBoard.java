package com.parkinglot.model;

import lombok.Data;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
public class DisplayBoard {
    private final int floorNumber;
    private final Map<SpotType, Integer> availableSpots;
    
    public DisplayBoard(int floorNumber) {
        this.floorNumber = floorNumber;
        this.availableSpots = new ConcurrentHashMap<>();
        for (SpotType type : SpotType.values()) {
            availableSpots.put(type, 0);
        }
    }
    
    public void updateAvailability(SpotType type, int count) {
        availableSpots.put(type, count);
    }
    
    public String getDisplayText() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Floor %d:\n", floorNumber));
        for (Map.Entry<SpotType, Integer> entry : availableSpots.entrySet()) {
            sb.append(String.format("  %s: %d available\n", entry.getKey(), entry.getValue()));
        }
        return sb.toString();
    }
}
