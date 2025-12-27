package com.parkinglot;

import com.parkinglot.model.*;
import com.parkinglot.strategy.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

class ParkingStrategyTest {
    private List<Floor> floors;
    
    @BeforeEach
    void setUp() {
        Floor floor0 = new Floor(0);
        Floor floor1 = new Floor(1);
        
        // Floor 0: 5 compact spots
        for (int i = 1; i <= 5; i++) {
            ParkingSpot spot = new ParkingSpot("F0-S" + i, SpotType.COMPACT, 0, i);
            floor0.addSpot(spot);
        }
        
        // Floor 1: 5 compact spots
        for (int i = 1; i <= 5; i++) {
            ParkingSpot spot = new ParkingSpot("F1-S" + i, SpotType.COMPACT, 1, i);
            floor1.addSpot(spot);
        }
        
        floors = Arrays.asList(floor0, floor1);
    }
    
    @Test
    @DisplayName("NearestFloorStrategy should prefer entry floor")
    void shouldPreferEntryFloor() {
        ParkingStrategy strategy = new NearestFloorStrategy();
        ParkingSpot spot = strategy.findSpot(floors, VehicleType.CAR, 1);
        
        assertThat(spot).isNotNull();
        assertThat(spot.getFloor()).isEqualTo(1);
    }
    
    @Test
    @DisplayName("SmallestFitStrategy should find smallest suitable spot")
    void shouldFindSmallestFit() {
        ParkingStrategy strategy = new SmallestFitStrategy();
        ParkingSpot spot = strategy.findSpot(floors, VehicleType.CAR, 0);
        
        assertThat(spot).isNotNull();
        assertThat(spot.getType()).isEqualTo(SpotType.COMPACT);
    }
}
