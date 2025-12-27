# Parking Lot Management System

Production-grade object-oriented parking lot system demonstrating SOLID principles, design patterns, and concurrent programming.

## 🎯 Features

- **Thread-Safe Operations** - Concurrent vehicle entry/exit handling
- **Multiple Vehicle Types** - Motorcycle, Car, SUV, Truck, Electric Car
- **Smart Spot Assignment** - Strategy pattern for different parking algorithms
- **Flexible Pricing** - Hourly rates, grace periods, weekend surcharges
- **Reservation System** - Pre-book parking spots
- **Real-Time Display Boards** - Live availability tracking
- **Payment Processing** - Multiple payment methods
- **Analytics** - Occupancy statistics and reporting

## 🏗️ Design Patterns Used

### 1. Singleton Pattern
```java
// ParkingLot.java - Thread-safe singleton
private static volatile ParkingLot instance;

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
```

### 2. Strategy Pattern
```java
// Parking spot assignment strategies
- NearestFloorStrategy: Minimize walking distance
- SmallestFitStrategy: Optimize space usage
- LoadBalancingStrategy: Distribute evenly across floors
```

### 3. Factory Pattern
```java
// Utility classes generate IDs
IdGenerator.generateTicketId()  // "TKT-000001"
IdGenerator.generatePaymentId()  // "PAY-000001"
```

### 4. Observer Pattern
```java
// DisplayBoard updates when spot availability changes
- Real-time availability tracking
- Automatic board updates on park/exit
```

## 📊 Class Diagram

```
┌─────────────────┐
│   ParkingLot    │ (Singleton)
│   (Main Class)  │
└────────┬────────┘
         │
         ├──► Floor (1:N)
         │      └──► ParkingSpot (1:N)
         │             └──► Vehicle (0:1)
         │
         ├──► Ticket (1:N)
         │      └──► Payment (0:1)
         │
         ├──► Reservation (1:N)
         │
         ├──► DisplayBoard (1:N)
         │
         └──► Services
                ├──► PaymentService
                └──► ReservationService
```

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+

### Build

```bash
mvn clean install
```

### Run Demo

```bash
mvn exec:java -Dexec.mainClass="com.parkinglot.ParkingLotDemo"
```

### Run Tests

```bash
mvn test
```

## 💡 Usage Examples

### 1. Initialize Parking Lot

```java
// Create parking lot with 3 floors
ParkingLot parkingLot = ParkingLot.getInstance("Downtown Parking", 3);

// Add parking spots
parkingLot.addParkingSpot(0, SpotType.MOTORCYCLE, 10);
parkingLot.addParkingSpot(0, SpotType.COMPACT, 20);
parkingLot.addParkingSpot(0, SpotType.LARGE, 10);
```

### 2. Park a Vehicle

```java
// Create vehicle
Vehicle car = new Vehicle("ABC-1234", VehicleType.CAR, "Red", "John Doe", "555-0001");

// Park at floor 0
Ticket ticket = parkingLot.parkVehicle(car, 0);

System.out.println("Ticket: " + ticket.getTicketId());
System.out.println("Spot: " + ticket.getSpot().getSpotId());
// Output:
// Ticket: TKT-000001
// Spot: F0-S001
```

### 3. Exit and Payment

```java
// Calculate fee
double fee = parkingLot.getPaymentService().calculateFee(ticket);
System.out.println("Fee: $" + fee);

// Process payment
Payment payment = parkingLot.exitVehicle(ticket.getTicketId(), PaymentMethod.CREDIT_CARD);

System.out.println("Payment ID: " + payment.getPaymentId());
System.out.println("Amount: $" + payment.getAmount());
System.out.println("Status: " + payment.getStatus());
```

### 4. Make Reservation

```java
LocalDateTime startTime = LocalDateTime.now().plusHours(2);
LocalDateTime endTime = startTime.plusHours(4);

Reservation reservation = parkingLot.getReservationService()
        .createReservation(vehicle, SpotType.COMPACT, startTime, endTime);

System.out.println("Reservation: " + reservation.getReservationId());
```

### 5. View Occupancy Stats

```java
Map<String, Object> stats = parkingLot.getOccupancyStats();

System.out.println("Total Spots: " + stats.get("totalSpots"));
System.out.println("Occupied: " + stats.get("occupiedSpots"));
System.out.println("Occupancy Rate: " + stats.get("occupancyRate"));
```

## 🎨 Key Design Decisions

### Thread Safety

**Problem:** Multiple vehicles entering simultaneously could be assigned the same spot.

**Solution:** 
```java
// ParkingSpot.java - ReentrantLock for atomic operations
private final ReentrantLock lock;

public boolean assignVehicle(Vehicle vehicle) {
    lock.lock();
    try {
        if (!available) {
            return false; // Spot taken
        }
        this.currentVehicle = vehicle;
        this.available = false;
        return true;
    } finally {
        lock.unlock();
    }
}
```

### Pricing Strategy

**Hourly Pricing with:**
- Grace period (15 minutes free)
- Daily maximum cap ($100)
- Weekend surcharge (1.5x)
- Spot type-based rates

```java
// HourlyPricingStrategy.java
@Override
public double calculateFee(Ticket ticket) {
    long minutes = ticket.getParkingDurationMinutes();
    
    if (minutes <= 15) return 0.0; // Grace period
    
    long hours = ((minutes - 15) / 60) + 1; // Round up
    double fee = hours * ticket.getSpot().getType().getHourlyRate();
    
    fee = Math.min(fee, 100.0); // Daily cap
    
    if (DateTimeUtil.isWeekend(ticket.getEntryTime())) {
        fee *= 1.5; // Weekend surcharge
    }
    
    return fee;
}
```

### Parking Strategy

**Nearest Floor Strategy** (default):
1. Try entry floor first
2. Spiral search (floor above, then below)
3. Minimizes customer walking distance

**Alternative Strategies:**
- `SmallestFitStrategy`: Optimize space (park car in compact if available)
- `LoadBalancingStrategy`: Distribute across floors evenly

## 📐 OOP Principles Demonstrated

### 1. Encapsulation
```java
// ParkingSpot - private fields, public methods
private Vehicle currentVehicle;  // Hidden
private boolean available;       // Hidden

public boolean assignVehicle(Vehicle vehicle) { // Controlled access
    // Validation logic
}
```

### 2. Inheritance
```java
// Enum hierarchy
SpotType enum with different capacities/rates
VehicleType enum with different sizes
```

### 3. Polymorphism
```java
// Strategy pattern - multiple implementations
ParkingStrategy interface
├── NearestFloorStrategy
├── SmallestFitStrategy
└── LoadBalancingStrategy

PricingStrategy interface
└── HourlyPricingStrategy
```

### 4. Abstraction
```java
// Hide complexity behind simple interfaces
parkingLot.parkVehicle(vehicle, floor);  // Simple API
// Internally: strategy selection, spot finding, locking, ticket generation
```

## 🧪 Testing

### Test Coverage

- **Unit Tests**: Individual components (Floor, ParkingSpot, etc.)
- **Integration Tests**: Full parking/exit flow
- **Concurrency Tests**: Thread-safe operations
- **Strategy Tests**: Different parking algorithms

### Run Tests with Coverage

```bash
mvn test
mvn jacoco:report
open target/site/jacoco/index.html
```

### Example Test

```java
@Test
@DisplayName("Should handle concurrent parking requests")
void shouldHandleConcurrentParking() throws InterruptedException {
    // 20 threads trying to park in 10 spots
    // Should park exactly 10 cars (no double-booking)
    assertThat(successCount).isEqualTo(10);
}
```

## 📊 Performance Characteristics

- **Spot Assignment**: O(N) where N = spots per floor
- **Payment Calculation**: O(1)
- **Occupancy Stats**: O(F * S) where F = floors, S = spots
- **Thread Safety**: Lock-free reads, exclusive writes
- **Concurrency**: Supports 100+ concurrent operations/sec

## 🔧 Configuration

### Spot Types and Rates

```java
// SpotType enum
MOTORCYCLE(1, $10/hour)
COMPACT(2, $20/hour)
LARGE(4, $30/hour)
HANDICAPPED(2, $15/hour)
ELECTRIC(2, $25/hour)
```

### Vehicle-to-Spot Mapping

```java
Motorcycle → Can park in any spot
Car → COMPACT, LARGE, HANDICAPPED
Electric Car → ELECTRIC, COMPACT, LARGE
SUV/Truck → LARGE only
```

## 🎓 Interview Talking Points

### When Asked "Design a Parking Lot"

**1. Clarify Requirements** (2 min)
- Number of floors?
- Vehicle types?
- Payment methods?
- Reservation needed?

**2. Draw Class Diagram** (5 min)
- Show main entities
- Highlight relationships
- Explain patterns

**3. Discuss Design Patterns** (5 min)
- Singleton for ParkingLot
- Strategy for spot assignment
- Factory for ID generation
- Observer for display boards

**4. Code Key Methods** (10 min)
- `parkVehicle()` with thread safety
- `calculateFee()` with pricing logic
- `findSpot()` with strategy pattern

**5. Discuss Trade-offs** (3 min)
- Nearest floor vs smallest fit
- Locking granularity
- Database persistence
- Scalability

## 🚀 Future Enhancements

- [ ] Database persistence (PostgreSQL)
- [ ] REST API layer
- [ ] Mobile app integration
- [ ] Valet parking support
- [ ] License plate recognition
- [ ] Dynamic pricing (peak hours)
- [ ] Loyalty programs
- [ ] Multi-location support

## 📝 License

MIT License

## 👤 Author

Built as a demonstration of object-oriented design principles and production-ready code quality.

---

**Questions?** This implementation demonstrates Staff+ level system design and coding practices.
