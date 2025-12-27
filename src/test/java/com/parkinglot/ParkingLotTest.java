package com.parkinglot;

import com.parkinglot.exception.SpotNotFoundException;
import com.parkinglot.model.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

@Disabled
class ParkingLotTest {
    private ParkingLot parkingLot;
    
    @BeforeEach
    void setUp() {
        parkingLot = ParkingLot.getInstance("Test Parking", 2);
        parkingLot.addParkingSpot(0, SpotType.COMPACT, 10);
        parkingLot.addParkingSpot(0, SpotType.LARGE, 5);
        parkingLot.addParkingSpot(1, SpotType.MOTORCYCLE, 10);
    }
    
    @Test
    @DisplayName("Should park vehicle successfully")
    void shouldParkVehicle() {
        Vehicle car = new Vehicle("ABC-123", VehicleType.CAR);
        Ticket ticket = parkingLot.parkVehicle(car, 0);
        
        assertThat(ticket).isNotNull();
        assertThat(ticket.getTicketId()).startsWith("TKT-");
        assertThat(ticket.getVehicle()).isEqualTo(car);
        assertThat(ticket.getSpot().isAvailable()).isFalse();
    }
    
    @Test
    @DisplayName("Should throw exception when no spots available")
    void shouldThrowWhenNoSpots() {
        // Fill all compact spots
        for (int i = 0; i < 10; i++) {
            Vehicle car = new Vehicle("CAR-" + i, VehicleType.CAR);
            parkingLot.parkVehicle(car, 0);
        }
        
        // Next car should fail
        Vehicle car = new Vehicle("CAR-99", VehicleType.CAR);
        assertThatThrownBy(() -> parkingLot.parkVehicle(car, 0))
                .isInstanceOf(SpotNotFoundException.class);
    }
    
    @Test
    @DisplayName("Should process payment and exit")
    void shouldProcessPaymentAndExit() {
        Vehicle car = new Vehicle("XYZ-789", VehicleType.CAR);
        Ticket ticket = parkingLot.parkVehicle(car, 0);
        
        Payment payment = parkingLot.exitVehicle(ticket.getTicketId(), PaymentMethod.CREDIT_CARD);
        
        assertThat(payment).isNotNull();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(ticket.getSpot().isAvailable()).isTrue();
    }
    
    @Test
    @DisplayName("Should track occupancy correctly")
    void shouldTrackOccupancy() {
        var stats1 = parkingLot.getOccupancyStats();
        int initialAvailable = (int) stats1.get("availableSpots");
        
        Vehicle car = new Vehicle("TEST-1", VehicleType.CAR);
        parkingLot.parkVehicle(car, 0);
        
        var stats2 = parkingLot.getOccupancyStats();
        int afterParking = (int) stats2.get("availableSpots");
        
        assertThat(afterParking).isEqualTo(initialAvailable - 1);
    }
}
