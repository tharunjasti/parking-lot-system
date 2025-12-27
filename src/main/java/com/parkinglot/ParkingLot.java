package com.parkinglot;

import com.parkinglot.exception.SpotNotFoundException;
import com.parkinglot.model.*;
import com.parkinglot.payment.HourlyPricingStrategy;
import com.parkinglot.service.PaymentService;
import com.parkinglot.service.ReservationService;
import com.parkinglot.strategy.NearestFloorStrategy;
import com.parkinglot.strategy.ParkingStrategy;
import com.parkinglot.util.IdGenerator;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Main Parking Lot class (Singleton pattern).
 * Thread-safe implementation for managing parking operations.
 */
@Slf4j
public class ParkingLot {
    private static volatile ParkingLot instance;
    
    private final String name;
    private final List<Floor> floors;
    private final Map<String, Ticket> activeTickets;
    private final Map<String, DisplayBoard> displayBoards;
    private final ParkingStrategy parkingStrategy;
    private final PaymentService paymentService;
    private final ReservationService reservationService;
    
    private ParkingLot(String name, int numFloors) {
        this.name = name;
        this.floors = new ArrayList<>();
        this.activeTickets = new ConcurrentHashMap<>();
        this.displayBoards = new ConcurrentHashMap<>();
        this.parkingStrategy = new NearestFloorStrategy();
        this.paymentService = new PaymentService(new HourlyPricingStrategy());
        this.reservationService = new ReservationService();
        
        // Initialize floors
        for (int i = 0; i < numFloors; i++) {
            Floor floor = new Floor(i);
            floors.add(floor);
            displayBoards.put("Floor-" + i, new DisplayBoard(i));
        }
        
        log.info("Parking lot '{}' initialized with {} floors", name, numFloors);
    }
    
    /**
     * Get singleton instance (thread-safe double-checked locking).
     */
    public static ParkingLot getInstance(String name, int numFloors) {
        if (instance == null) {
            synchronized (ParkingLot.class) {
                if (instance == null) {
                    instance = new ParkingLot(name, numFloors);
                }
            }
        }
        return instance;
    }
    
    /**
     * Add parking spot to a floor.
     */
    public void addParkingSpot(int floorNumber, SpotType type, int count) {
        if (floorNumber < 0 || floorNumber >= floors.size()) {
            throw new IllegalArgumentException("Invalid floor number");
        }
        
        Floor floor = floors.get(floorNumber);
        for (int i = 0; i < count; i++) {
            int spotNumber = floor.getSpots().size() + 1;
            String spotId = IdGenerator.generateSpotId(floorNumber, spotNumber);
            ParkingSpot spot = new ParkingSpot(spotId, type, floorNumber, spotNumber);
            floor.addSpot(spot);
        }
        
        updateDisplayBoard(floorNumber);
        log.info("Added {} {} spots to floor {}", count, type, floorNumber);
    }
    
    /**
     * Park a vehicle - main entry point.
     */
    public Ticket parkVehicle(Vehicle vehicle, int entryFloor) {
        log.info("Attempting to park vehicle: {}", vehicle.getLicensePlate());
        
        // Find available spot using strategy
        ParkingSpot spot = parkingStrategy.findSpot(floors, vehicle.getType(), entryFloor);
        
        if (spot == null) {
            throw new SpotNotFoundException(
                "No available spot for vehicle type: " + vehicle.getType()
            );
        }
        
        // Assign vehicle to spot (thread-safe)
        if (!spot.assignVehicle(vehicle)) {
            // Spot was taken by another thread, try again
            return parkVehicle(vehicle, entryFloor);
        }
        
        // Generate ticket
        String ticketId = IdGenerator.generateTicketId();
        Ticket ticket = new Ticket(ticketId, vehicle, spot);
        activeTickets.put(ticketId, ticket);
        
        // Update display board
        updateDisplayBoard(spot.getFloor());
        
        log.info("Vehicle {} parked at spot {}", vehicle.getLicensePlate(), spot.getSpotId());
        return ticket;
    }
    
    /**
     * Exit - process payment and release spot.
     */
    public Payment exitVehicle(String ticketId, PaymentMethod paymentMethod) {
        Ticket ticket = activeTickets.get(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Invalid ticket ID");
        }
        
        // Process payment
        Payment payment = paymentService.processPayment(ticket, paymentMethod);
        
        // Release parking spot
        ParkingSpot spot = ticket.getSpot();
        spot.removeVehicle();
        
        // Remove from active tickets
        activeTickets.remove(ticketId);
        
        // Update display board
        updateDisplayBoard(spot.getFloor());
        
        log.info("Vehicle {} exited, payment: ${}", 
                ticket.getVehicle().getLicensePlate(), payment.getAmount());
        
        return payment;
    }
    
    /**
     * Get current occupancy statistics.
     */
    public Map<String, Object> getOccupancyStats() {
        int totalSpots = floors.stream()
                .mapToInt(floor -> floor.getSpots().size())
                .sum();
        
        int occupiedSpots = floors.stream()
                .flatMap(floor -> floor.getSpots().stream())
                .mapToInt(spot -> spot.isAvailable() ? 0 : 1)
                .sum();
        
        double occupancyRate = totalSpots > 0 ? (double) occupiedSpots / totalSpots * 100 : 0;
        
        return Map.of(
                "totalSpots", totalSpots,
                "occupiedSpots", occupiedSpots,
                "availableSpots", totalSpots - occupiedSpots,
                "occupancyRate", String.format("%.1f%%", occupancyRate),
                "activeTickets", activeTickets.size()
        );
    }
    
    /**
     * Update display board for a floor.
     */
    private void updateDisplayBoard(int floorNumber) {
        DisplayBoard board = displayBoards.get("Floor-" + floorNumber);
        if (board != null) {
            Floor floor = floors.get(floorNumber);
            for (SpotType type : SpotType.values()) {
                int available = (int) floor.getSpots().stream()
                        .filter(spot -> spot.getType() == type && spot.isAvailable())
                        .count();
                board.updateAvailability(type, available);
            }
        }
    }
    
    /**
     * Get display board for a floor.
     */
    public String getDisplayBoard(int floorNumber) {
        DisplayBoard board = displayBoards.get("Floor-" + floorNumber);
        return board != null ? board.getDisplayText() : "Floor not found";
    }
    
    // Getters
    public PaymentService getPaymentService() {
        return paymentService;
    }
    
    public ReservationService getReservationService() {
        return reservationService;
    }
    
    public List<Floor> getFloors() {
        return floors;
    }
    
    public Map<String, Ticket> getActiveTickets() {
        return activeTickets;
    }
}
