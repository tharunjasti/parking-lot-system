# Parking Lot System - Design Document

## Table of Contents
1. [System Overview](#system-overview)
2. [Design Patterns](#design-patterns)
3. [Class Structure](#class-structure)
4. [Thread Safety](#thread-safety)
5. [Scalability](#scalability)
6. [Trade-offs](#trade-offs)

## System Overview

### Requirements

**Functional:**
- Support multiple vehicle types (Motorcycle, Car, SUV, Truck, Electric)
- Multiple floors with different spot types
- Entry/Exit with ticket generation
- Payment processing with multiple methods
- Reservation system
- Real-time availability display

**Non-Functional:**
- Thread-safe for concurrent access
- Scalable to 1000+ spots
- Response time < 100ms for parking operations
- Extensible for new features

### Architecture

```
┌────────────────────────────────────────┐
│         Presentation Layer             │
│    (ParkingLotDemo, Future REST API)   │
└────────────┬───────────────────────────┘
             │
┌────────────▼───────────────────────────┐
│         Service Layer                  │
│  (PaymentService, ReservationService)  │
└────────────┬───────────────────────────┘
             │
┌────────────▼───────────────────────────┐
│         Business Logic                 │
│      (ParkingLot - Singleton)          │
└────────────┬───────────────────────────┘
             │
┌────────────▼───────────────────────────┐
│         Domain Model                   │
│  (Floor, ParkingSpot, Vehicle, Ticket) │
└────────────────────────────────────────┘
```

## Design Patterns

### 1. Singleton Pattern (ParkingLot)

**Why?**
- Only one parking lot instance should exist
- Global access point needed
- Resource coordination

**Implementation:**
```java
private static volatile ParkingLot instance;

public static ParkingLot getInstance(String name, int numFloors) {
    if (instance == null) {  // First check (no locking)
        synchronized (ParkingLot.class) {
            if (instance == null) {  // Second check (with locking)
                instance = new ParkingLot(name, numFloors);
            }
        }
    }
    return instance;
}
```

**Double-Checked Locking:**
- Volatile ensures visibility across threads
- First check avoids unnecessary synchronization
- Second check ensures only one instance created
- Synchronized block provides thread safety

### 2. Strategy Pattern (Parking Spot Assignment)

**Why?**
- Different parking algorithms for different scenarios
- Easy to add new strategies
- Runtime strategy selection

**Implementations:**

**NearestFloorStrategy:**
- Minimizes customer walking distance
- Searches entry floor first, then spiral outward
- Best for customer convenience

**SmallestFitStrategy:**
- Optimizes space utilization
- Parks car in smallest suitable spot
- Best for maximizing capacity

**LoadBalancingStrategy:**
- Distributes vehicles evenly
- Balances load across floors
- Best for uniform wear and tear

### 3. Factory Pattern (ID Generation)

**Why?**
- Centralized ID generation logic
- Consistent ID formats
- Easy to change ID scheme

```java
public class IdGenerator {
    public static String generateTicketId() {
        return "TKT-" + counter.getAndIncrement();
    }
}
```

### 4. Observer Pattern (Display Boards)

**Concept:**
- Display boards observe parking spot changes
- Automatic updates on park/exit events
- Decouples display logic from parking logic

**Implementation:**
```java
private void updateDisplayBoard(int floorNumber) {
    DisplayBoard board = displayBoards.get("Floor-" + floorNumber);
    // Update availability counts
    board.updateAvailability(type, count);
}
```

## Class Structure

### Core Entities

**ParkingLot (Singleton)**
- Manages all floors
- Coordinates parking operations
- Maintains active tickets
- Thread-safe singleton instance

**Floor**
- Contains parking spots
- Tracks availability per spot type
- Provides spot search functionality

**ParkingSpot**
- Individual parking location
- Thread-safe vehicle assignment
- Type-based capacity checking

**Vehicle**
- License plate, type, owner info
- Immutable value object

**Ticket**
- Entry/exit tracking
- Payment status
- Duration calculation

**Payment**
- Transaction details
- Multiple payment methods
- Status tracking

**Reservation**
- Pre-booking functionality
- Time-based validity
- Spot assignment

### Services

**PaymentService**
- Fee calculation using PricingStrategy
- Payment processing
- Transaction management

**ReservationService**
- Create/cancel reservations
- Validate time ranges
- Track reservation status

### Strategies

**ParkingStrategy (interface)**
- `findSpot(floors, vehicleType, entryFloor): ParkingSpot`

**PricingStrategy (interface)**
- `calculateFee(ticket): double`

## Thread Safety

### Problem
Multiple vehicles entering/exiting simultaneously could cause:
- Double-booking of spots
- Race conditions in availability counts
- Inconsistent ticket states

### Solution

**1. Spot-Level Locking**
```java
// ParkingSpot.java
private final ReentrantLock lock;

public boolean assignVehicle(Vehicle vehicle) {
    lock.lock();
    try {
        if (!available) return false;
        this.currentVehicle = vehicle;
        this.available = false;
        return true;
    } finally {
        lock.unlock();
    }
}
```

**Benefits:**
- Fine-grained locking (per spot)
- No global contention
- High concurrency

**2. Atomic Operations**
```java
// Floor.java
private final AtomicInteger availableSpots;

// Thread-safe increment/decrement
availableSpots.incrementAndGet();
availableSpots.decrementAndGet();
```

**3. Concurrent Collections**
```java
// ParkingLot.java
private final Map<String, Ticket> activeTickets = new ConcurrentHashMap<>();
```

**4. Retry on Conflict**
```java
public Ticket parkVehicle(Vehicle vehicle, int entryFloor) {
    ParkingSpot spot = findSpot(...);
    
    if (!spot.assignVehicle(vehicle)) {
        // Spot taken by another thread, try again
        return parkVehicle(vehicle, entryFloor);
    }
    // ...
}
```

## Scalability

### Current Capacity
- Designed for 100-1000 spots
- Handles 100+ concurrent operations/sec
- In-memory data structures

### Scaling Strategies

**Horizontal Scaling:**
```
Load Balancer
├─→ Parking Lot Instance 1 (Floors 0-2)
├─→ Parking Lot Instance 2 (Floors 3-5)
└─→ Parking Lot Instance 3 (Floors 6-8)
```

**Database Integration:**
```
ParkingLot (Application)
     ↓
Cache Layer (Redis)
     ↓
Database (PostgreSQL)
```

**Optimizations:**
1. **Caching:** Redis for hot data (active tickets, availability)
2. **Sharding:** Partition by floor or zone
3. **Read Replicas:** Separate read/write databases
4. **Message Queue:** Async processing for analytics

### Performance Metrics

**Current (In-Memory):**
- Park operation: ~5ms (average)
- Exit operation: ~10ms (with payment)
- Find spot: O(N) where N = spots per floor
- Occupancy stats: O(F × S) where F = floors, S = spots

**Optimized (Database):**
- Park operation: ~50ms (with DB write)
- Find spot: O(log N) with indexes
- Can handle 10K+ spots

## Trade-offs

### Design Decisions

**1. Locking Granularity**

**Chosen:** Spot-level locking (fine-grained)

**Alternatives:**
- Floor-level locking: Simpler but lower concurrency
- Global locking: Very simple but terrible concurrency
- Lock-free: Complex, requires advanced techniques

**Trade-off:**
- ✅ High concurrency
- ✅ No global bottleneck
- ❌ More complex code
- ❌ Risk of deadlock (mitigated with fairness)

**2. Spot Assignment Strategy**

**Chosen:** Pluggable strategy pattern

**Alternatives:**
- Fixed algorithm: Simpler but inflexible
- AI/ML-based: Optimal but complex and slow

**Trade-off:**
- ✅ Flexible, easy to change
- ✅ Different strategies for different needs
- ❌ Slight overhead from abstraction

**3. In-Memory vs Database**

**Chosen:** In-memory (current implementation)

**Database:** Future enhancement

**Trade-off (In-Memory):**
- ✅ Very fast (< 10ms operations)
- ✅ Simple implementation
- ❌ Not persistent (data lost on restart)
- ❌ Limited by RAM

**Trade-off (Database):**
- ✅ Persistent
- ✅ Scales to millions of records
- ❌ Slower (~50-100ms)
- ❌ More complex

**4. Pricing Strategy**

**Chosen:** Hourly with grace period and caps

**Alternatives:**
- Flat rate: Simple but not fair
- Dynamic pricing: Optimal revenue but complex
- Subscription: Predictable but limits flexibility

**Trade-off:**
- ✅ Fair to customers
- ✅ Easy to understand
- ✅ Balances revenue and simplicity
- ❌ Not optimal for peak demand

## Extension Points

### Adding New Features

**1. Valet Parking:**
```java
class ValetParkingStrategy implements ParkingStrategy {
    // Park car in farthest available spot
    // Customer doesn't need to walk
}
```

**2. EV Charging:**
```java
class ElectricSpot extends ParkingSpot {
    private ChargingStation chargingStation;
    private boolean isCharging;
}
```

**3. Dynamic Pricing:**
```java
class PeakHourPricingStrategy implements PricingStrategy {
    // 2x rate during 8am-6pm
    // 0.5x rate during night
}
```

**4. Loyalty Program:**
```java
class LoyaltyPricingStrategy implements PricingStrategy {
    // Apply discount based on customer tier
}
```

## Conclusion

This parking lot system demonstrates:

✅ **OOP Principles** - Encapsulation, Inheritance, Polymorphism, Abstraction  
✅ **Design Patterns** - Singleton, Strategy, Factory, Observer  
✅ **Thread Safety** - Fine-grained locking, atomic operations  
✅ **Scalability** - Extensible architecture, clear scaling path  
✅ **Clean Code** - SOLID principles, readable, maintainable  

**Best suited for:**
- Technical interviews (FAANG, Staff+ roles)
- Portfolio projects
- Learning OOP and design patterns
- Real-world parking lot management (with DB integration)
