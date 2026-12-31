# CodeAlpha Task 4 — Hotel Reservation System

**Submitted by:** Mohammad Afzal Badar  
**Student ID:** CA/DF1/443271

## Features
- Room categories: Standard, Deluxe, and Suite, with sample nightly rates in INR.
- Search room availability by check-in/check-out dates and category.
- Book an available room and calculate the stay total.
- Simulated payment confirmation (no real payment is processed).
- View booking details and cancel an active reservation.
- Prevent overlapping active reservations for the same room.
- Save and reload booking records using a local CSV file (`reservations.csv`).
- Object-oriented design with `Room` and `Reservation` classes and an enum for room types.

## Requirements
Java Development Kit (JDK) 8 or later.

## Compile and run
Open a terminal in this folder and run:

```bash
javac HotelReservationSystem.java
java HotelReservationSystem
```

The CSV file is created in the program's current working directory when a booking is made or the application exits. The room inventory is sample/demo data and payment is simulated only.
