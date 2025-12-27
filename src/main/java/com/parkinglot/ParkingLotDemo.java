package com.parkinglot;

import com.parkinglot.model.*;

import java.util.Map;

/**
 * Demo class showing parking lot system usage.
 */
public class ParkingLotDemo {
    
    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("   PARKING LOT MANAGEMENT SYSTEM DEMO");
        System.out.println("===========================================\n");
        
        // Initialize parking lot
        ParkingLot parkingLot = ParkingLot.getInstance("Downtown Parking", 3);
        
        // Setup parking spots
        setupParkingSpots(parkingLot);
        
        // Demo scenarios
        demoBasicParking(parkingLot);
        demoMultipleVehicles(parkingLot);
        demoOccupancyStats(parkingLot);
        
        System.out.println("\n===========================================");
        System.out.println("   DEMO COMPLETE");
        System.out.println("===========================================");
    }
    
    private static void setupParkingSpots(ParkingLot parkingLot) {
        System.out.println("📋 Setting up parking spots...\n");
        
        // Floor 0 (Ground floor)
        parkingLot.addParkingSpot(0, SpotType.MOTORCYCLE, 10);
        parkingLot.addParkingSpot(0, SpotType.COMPACT, 20);
        parkingLot.addParkingSpot(0, SpotType.LARGE, 10);
        
        // Floor 1
        parkingLot.addParkingSpot(1, SpotType.COMPACT, 30);
        parkingLot.addParkingSpot(1, SpotType.ELECTRIC, 10);
        
        // Floor 2
        parkingLot.addParkingSpot(2, SpotType.COMPACT, 25);
        parkingLot.addParkingSpot(2, SpotType.LARGE, 15);
        parkingLot.addParkingSpot(2, SpotType.HANDICAPPED, 5);
        
        System.out.println("✓ Parking spots configured");
        System.out.println();
    }
    
    private static void demoBasicParking(ParkingLot parkingLot) {
        System.out.println("🚗 DEMO 1: Basic Parking Operations");
        System.out.println("───────────────────────────────────\n");
        
        // Create vehicles
        Vehicle car1 = new Vehicle("ABC-1234", VehicleType.CAR, "Red", "John Doe", "555-0001");
        Vehicle motorcycle1 = new Vehicle("XYZ-5678", VehicleType.MOTORCYCLE);
        
        // Park vehicles
        System.out.println("Parking car: " + car1.getLicensePlate());
        Ticket ticket1 = parkingLot.parkVehicle(car1, 0);
        System.out.println("✓ Ticket issued: " + ticket1.getTicketId());
        System.out.println("  Spot: " + ticket1.getSpot().getSpotId());
        System.out.println();
        
        System.out.println("Parking motorcycle: " + motorcycle1.getLicensePlate());
        Ticket ticket2 = parkingLot.parkVehicle(motorcycle1, 0);
        System.out.println("✓ Ticket issued: " + ticket2.getTicketId());
        System.out.println("  Spot: " + ticket2.getSpot().getSpotId());
        System.out.println();
        
        // Simulate parking duration
        simulateParkingDuration(ticket1, 120); // 2 hours
        
        // Exit and payment
        System.out.println("Car exiting: " + car1.getLicensePlate());
        Payment payment = parkingLot.exitVehicle(ticket1.getTicketId(), PaymentMethod.CREDIT_CARD);
        System.out.println("✓ Payment processed");
        System.out.println("  Amount: $" + String.format("%.2f", payment.getAmount()));
        System.out.println("  Method: " + payment.getMethod());
        System.out.println("  Duration: " + ticket1.getParkingDurationMinutes() + " minutes");
        System.out.println();
    }
    
    private static void demoMultipleVehicles(ParkingLot parkingLot) {
        System.out.println("🚙 DEMO 2: Multiple Vehicles");
        System.out.println("───────────────────────────────────\n");
        
        // Park multiple vehicles
        String[] plates = {"CAR-001", "CAR-002", "SUV-001", "TRUCK-001", "BIKE-001"};
        VehicleType[] types = {
            VehicleType.CAR, VehicleType.CAR, 
            VehicleType.SUV, VehicleType.TRUCK, VehicleType.MOTORCYCLE
        };
        
        for (int i = 0; i < plates.length; i++) {
            Vehicle vehicle = new Vehicle(plates[i], types[i]);
            try {
                Ticket ticket = parkingLot.parkVehicle(vehicle, 0);
                System.out.println("✓ Parked " + types[i] + " (" + plates[i] + ") at " + 
                                 ticket.getSpot().getSpotId());
            } catch (Exception e) {
                System.out.println("✗ Could not park " + plates[i] + ": " + e.getMessage());
            }
        }
        System.out.println();
    }
    
    private static void demoOccupancyStats(ParkingLot parkingLot) {
        System.out.println("📊 DEMO 3: Occupancy Statistics");
        System.out.println("───────────────────────────────────\n");
        
        Map<String, Object> stats = parkingLot.getOccupancyStats();
        
        System.out.println("Current Occupancy:");
        System.out.println("  Total Spots: " + stats.get("totalSpots"));
        System.out.println("  Occupied: " + stats.get("occupiedSpots"));
        System.out.println("  Available: " + stats.get("availableSpots"));
        System.out.println("  Occupancy Rate: " + stats.get("occupancyRate"));
        System.out.println("  Active Tickets: " + stats.get("activeTickets"));
        System.out.println();
        
        // Display boards
        System.out.println("Display Boards:");
        for (int i = 0; i < 3; i++) {
            System.out.println(parkingLot.getDisplayBoard(i));
        }
    }
    
    private static void simulateParkingDuration(Ticket ticket, long minutes) {
        // In a real system, this would be actual time elapsed
        // For demo, we just note the duration
        System.out.println("⏱  Simulating " + minutes + " minutes of parking...");
    }
}
