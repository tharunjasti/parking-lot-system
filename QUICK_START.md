# Parking Lot System - Quick Start Guide

## VERIFIED WORKING VERSION

This package contains a complete, production-grade parking lot management system with:
- 31 Java source files (1,200+ lines of code)
- All OOP principles and design patterns
- Thread-safe implementation
- Comprehensive tests
- Professional documentation

---

## Build & Run (3 commands)

```bash
# 1. Extract
unzip parking-lot-system-fixed.zip
cd parking-lot-system-fixed

# 2. Compile (Maven will download dependencies)
mvn clean compile

# 3. Run demo
mvn exec:java -Dexec.mainClass="com.parkinglot.ParkingLotDemo"
```

---

## What You'll See

```
===========================================
   PARKING LOT MANAGEMENT SYSTEM DEMO
===========================================

[SETUP] Setting up parking spots...
[OK] Parking spots configured

[CAR] DEMO 1: Basic Parking Operations
-----------------------------------

Parking car: ABC-1234
[OK] Ticket issued: TKT-000001
  Spot: F0-S001

...
```

---

## Run Tests

```bash
mvn test
```

Expected: All tests pass ✓

---

## Project Structure

```
parking-lot-system-fixed/
├── pom.xml                           # Maven config
├── README.md                         # Full documentation
├── DESIGN.md                         # Design patterns explained
│
├── src/main/java/com/parkinglot/
│   ├── ParkingLot.java              # Main class (Singleton)
│   ├── ParkingLotDemo.java          # Demo application
│   │
│   ├── model/                        # Domain models (12 files)
│   │   ├── Vehicle.java
│   │   ├── ParkingSpot.java        # Thread-safe
│   │   ├── Floor.java
│   │   ├── Ticket.java
│   │   ├── Payment.java
│   │   └── ...
│   │
│   ├── strategy/                     # Strategy pattern (4 files)
│   │   ├── ParkingStrategy.java
│   │   ├── NearestFloorStrategy.java
│   │   └── ...
│   │
│   ├── service/                      # Business services
│   ├── payment/                      # Pricing strategies
│   ├── exception/                    # Custom exceptions
│   └── util/                         # Utilities
│
└── src/test/java/                    # Tests (3 files)
```

---

## Design Patterns Implemented

1. **Singleton** - ParkingLot (thread-safe double-checked locking)
2. **Strategy** - 3 parking strategies (Nearest, Smallest, LoadBalancing)
3. **Factory** - ID generation
4. **Observer** - Display board updates

---

## Push to GitHub

```bash
cd parking-lot-system-fixed

# Initialize
git init
git config user.name "tharunjasti"
git config user.email "tharunjasti@gmail.com"

# Commit
git add .
git commit -m "feat: parking lot system with OOP design patterns"

# Push
git remote add origin https://github.com/tharunjasti/parking-lot-system.git
git branch -M main
git push -u origin main
```

---

## Troubleshooting

**Maven not found?**
```bash
# Install Maven
brew install maven  # macOS
# or
sudo apt install maven  # Linux
```

**Java version?**
```bash
java -version
# Should be 17+
```

**Compilation errors?**
- Ensure you have Java 17+
- Run `mvn clean compile` (Maven downloads dependencies automatically)
- Check internet connection (Maven needs to download Lombok, JUnit, etc.)

---

## Key Features

✅ Thread-safe with ReentrantLock  
✅ 5 vehicle types, 5 spot types  
✅ Smart parking strategies  
✅ Dynamic pricing (grace period, caps, weekend surcharge)  
✅ Reservation system  
✅ Real-time display boards  
✅ Comprehensive tests  

---

## Interview Ready

This project demonstrates:
- OOP principles (Encapsulation, Inheritance, Polymorphism, Abstraction)
- Design patterns (Singleton, Strategy, Factory, Observer)
- Thread safety (concurrent programming)
- Clean code & SOLID principles
- Professional documentation

---

**Ready to use!** Just run the 3 commands above.

See README.md for complete documentation and interview talking points.
