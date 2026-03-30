# 🎫 Movie Ticket Booking System — LLD

A backend implementation of a **concurrent movie ticket booking system** built with Java, demonstrating core Low-Level Design (LLD) principles applied to a high-traffic ticketing platform.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Project Structure](#project-structure)
- [Class Diagram](#class-diagram)
- [LLD Principles](#lld-principles)
- [Design Patterns](#design-patterns)
- [Key Design Decisions](#key-design-decisions)
- [Getting Started](#getting-started)

---

## Overview

This system simulates the full workflow of a customer booking a movie ticket via a **Command Line Interface (CLI)**. It is designed with scalability and maintainability in mind — from browsing movies by city all the way to handling concurrent seat locking, dynamic pricing, and multi-method payments.

---

## Features

| Feature | Description |
|---|---|
| Browse & Search | Filter movies and theatres by city, language, date, and seat type |
| Seat Map Visibility | View show layout with seat types (Gold, Recliner) and live availability |
| Transactional Booking | All-or-nothing seat locking — no partial bookings ever persist |
| Dynamic Pricing | Base price adjusted by demand factor and seat category |
| Flexible Payments | UPI, Card, Wallet, and Net Banking via Strategy pattern |
| Cancellation & Refund | Cancel booking, release seats, and trigger source refund |
| Admin Panel | Add movies, theatres, screens, and shows via `AdminService` |

---

## Project Structure

```
src/
├── Main.java                      # CLI Controller & entry point
│
├── enums/                         # System-wide status & type definitions
│   ├── BookingStatus.java         # PENDING | CONFIRMED | EXPIRED
│   ├── PaymentMethod.java         # UPI | CARD | WALLET | NET_BANKING
│   ├── PaymentStatus.java         # PENDING | SUCCESS | FAILED | REFUNDED
│   ├── RefundStatus.java          # INITIATED | PROCESSED | FAILED
│   ├── SeatStatus.java            # AVAILABLE | LOCKED | BOOKED
│   ├── SeatType.java              # STANDARD | GOLD | RECLINER
│   └── ShowStatus.java            # ACTIVE | CANCELLED
│
├── model/                         # Domain entities
│   ├── Booking.java               # Links user, show, seats, payment
│   ├── Location.java              # City definition
│   ├── Movie.java                 # Movie metadata (title, genre, duration)
│   ├── Payment.java               # Payment transaction record
│   ├── Refund.java                # Refund record with lifecycle status
│   ├── Screen.java                # Physical screen within a theatre
│   ├── Seat.java                  # Seat with lock/release mechanics
│   ├── Show.java                  # Scheduled screening (movie + screen + time)
│   ├── Theatre.java               # Theatre with multiple screens
│   ├── Ticket.java                # Issued ticket with QR code per seat
│   └── User.java                  # Customer profile
│
├── repository/                    # Data access layer (CRUD)
│   ├── BookingRepository.java     # ConcurrentHashMap-backed store
│   ├── MovieRepository.java       # In-memory movie store
│   ├── ShowRepository.java        # In-memory show store
│   └── TheatreRepository.java     # In-memory theatre store
│
├── service/                       # Business logic layer
│   ├── AdminService.java          # Manage movies, theatres, screens, shows
│   ├── BookingService.java        # Seat locking, rollback, booking lifecycle
│   ├── PaymentService.java        # Payment initiation, retry, refund
│   ├── PricingEngine.java         # Price = basePrice × demandFactor + seatPremium
│   └── SearchService.java         # Query movies/theatres/shows by city
│
└── strategy/                      # Design patterns layer
    ├── IPaymentGateway.java       # Interface: initiatePayment, processRefund
    ├── CardGateway.java           # Credit/Debit card implementation
    ├── NetBankingGateway.java     # Net banking implementation
    ├── UPIGateway.java            # UPI implementation
    └── WalletGateway.java         # Wallet implementation
```

---

## Class Diagram

```mermaid
classDiagram
    direction TB

    %% ── Enums ──────────────────────────────────────
    class BookingStatus {
        <<enumeration>>
        PENDING
        CONFIRMED
        EXPIRED
    }
    class SeatStatus {
        <<enumeration>>
        AVAILABLE
        LOCKED
        BOOKED
    }
    class SeatType {
        <<enumeration>>
        STANDARD
        GOLD
        RECLINER
    }
    class ShowStatus {
        <<enumeration>>
        ACTIVE
        CANCELLED
    }
    class PaymentMethod {
        <<enumeration>>
        UPI
        CARD
        WALLET
        NET_BANKING
    }
    class PaymentStatus {
        <<enumeration>>
        PENDING
        SUCCESS
        FAILED
        REFUNDED
    }
    class RefundStatus {
        <<enumeration>>
        INITIATED
        PROCESSED
        FAILED
    }

    %% ── Domain Models ────────────────────────────────
    class Location {
        +UUID id
        +String name
        +String state
    }
    class Theatre {
        +UUID id
        +String name
        +String address
        +UUID cityId
        +addScreen()
        +getScreens()
    }
    class Screen {
        +UUID id
        +String name
        +UUID theatreId
        +int totalSeats
        +getSeatMap()
    }
    class Movie {
        +UUID id
        +String title
        +String genre
        +int durationMins
        +String language
        +String rating
    }
    class Show {
        +UUID id
        +UUID movieId
        +UUID screenId
        +DateTime startTime
        +double basePrice
        +float demandFactor
        +ShowStatus status
        +Map~UUID_Seat~ seats
        +getFormattedStartTime()
        +getSeatMap()
    }
    class Seat {
        +UUID id
        +UUID showId
        +String row
        +int number
        +SeatType type
        +SeatStatus status
        +DateTime lockedUntil
        +lock(userId) boolean
        +release()
        +book()
        +isAvailable() boolean
    }
    class User {
        +UUID id
        +String name
        +String email
        +String phone
        +double walletBalance
    }
    class Booking {
        +UUID id
        +UUID userId
        +UUID showId
        +List~UUID~ seatIds
        +double totalAmount
        +BookingStatus status
        +DateTime createdAt
        +DateTime expiresAt
        +confirm()
        +cancel()
        +expire()
    }
    class Ticket {
        +UUID id
        +UUID bookingId
        +UUID seatId
        +String qrCode
        +boolean isUsed
        +DateTime issuedAt
        +double price
        +validate()
        +markUsed()
    }
    class Payment {
        +UUID id
        +UUID bookingId
        +double amount
        +PaymentMethod method
        +PaymentStatus status
        +String gatewayTxnId
        +DateTime initiatedAt
        +getStatus()
        +retry()
    }
    class Refund {
        +UUID id
        +UUID paymentId
        +double amount
        +String reason
        +RefundStatus status
        +DateTime initiatedAt
        +DateTime settledAt
        +process()
    }

    %% ── Repositories ─────────────────────────────────
    class BookingRepository {
        -ConcurrentMap~UUID_Booking~ storage
        +save(booking) Booking
        +findById(id) Optional~Booking~
        +findByUserId(userId) List~Booking~
    }
    class MovieRepository {
        -Map~UUID_Movie~ storage
        +save(movie) Movie
        +findById(id) Optional~Movie~
        +findAll() List~Movie~
    }
    class ShowRepository {
        -Map~UUID_Show~ storage
        +save(show) Show
        +findById(id) Optional~Show~
        +findByMovieId(id) List~Show~
    }
    class TheatreRepository {
        -Map~UUID_Theatre~ storage
        +save(theatre) Theatre
        +findByCityId(id) List~Theatre~
    }

    %% ── Services ─────────────────────────────────────
    class BookingService {
        -PricingEngine pricingEngine
        -BookingRepository bookingRepo
        +bookTickets(show, seatIds, userId) Booking
        +cancelBooking(bookingId)
        +confirmPayment(bookingId)
        +releaseLocks()
        +expireBookings()
        +generateTickets(bookingId) List~Ticket~
    }
    class SearchService {
        +showTheatres(city) List~Theatre~
        +showMovies(city) List~Movie~
        +getShows(movieId, cityId) List~Show~
        +getSeatMap(showId) Map~UUID_Seat~
        +filterByDate(shows, date) List~Show~
        +filterByLanguage(shows, lang) List~Show~
    }
    class PaymentService {
        -IPaymentGateway gateway
        +initiatePayment(booking, method) Payment
        +confirmPayment(txnId)
        +initiateRefund(bookingId)
        +retryPayment(txnId)
        +getGateway(method) IPaymentGateway
        +handleWebhook(payload)
    }
    class PricingEngine {
        -Map basePriceMatrix
        -float surgeThreshold
        +calcPrice(show, seatType) double
        +applyDemandSurge(show)
        +updateDemand(showId)
    }
    class AdminService {
        +addMovie(details) Movie
        +addTheatre(details) Theatre
        +addScreen(theatreId) Screen
        +addShow(movieId, screenId, time) Show
        +cancelShow(showId)
        +updatePricing(showId, factor)
    }

    %% ── Payment Strategy ─────────────────────────────
    class IPaymentGateway {
        <<interface>>
        +initiatePayment(amount, details) PaymentStatus
        +processRefund(txnId, amount) RefundStatus
        +getStatus(txnId) PaymentStatus
        +validate(details) boolean
    }
    class UPIGateway {
        -String vpa
        -String upiApp
        +initiatePayment(amount, details) PaymentStatus
        +processRefund(txnId, amount) RefundStatus
        +getStatus(txnId) PaymentStatus
        +validate(details) boolean
    }
    class CardGateway {
        -String network
        -boolean isDebit
        -boolean supports3DS
        +initiatePayment(amount, details) PaymentStatus
        +processRefund(txnId, amount) RefundStatus
        +getStatus(txnId) PaymentStatus
        +validate(details) boolean
    }
    class WalletGateway {
        -String provider
        -String walletId
        +initiatePayment(amount, details) PaymentStatus
        +processRefund(txnId, amount) RefundStatus
        +getStatus(txnId) PaymentStatus
        +validate(details) boolean
    }
    class NetBankingGateway {
        -String bankCode
        -String bankName
        -String redirectUrl
        +initiatePayment(amount, details) PaymentStatus
        +processRefund(txnId, amount) RefundStatus
        +getStatus(txnId) PaymentStatus
        +validate(details) boolean
    }

    %% ── Relationships ────────────────────────────────

    Location "1" --> "*" Theatre : has
    Theatre "1" *-- "*" Screen : owns
    Screen "1" --> "*" Show : hosts
    Movie "1" --> "*" Show : scheduled as
    Show "1" *-- "*" Seat : contains

    User "1" --> "*" Booking : makes
    Booking --> Show : for
    Booking "1" *-- "*" Ticket : generates
    Booking "1" --> "1..*" Payment : paid via
    Payment "1" --> "0..1" Refund : refunded as

    Seat --> SeatType
    Seat --> SeatStatus
    Show --> ShowStatus
    Booking --> BookingStatus
    Payment --> PaymentStatus
    Payment --> PaymentMethod
    Refund --> RefundStatus

    BookingService --> BookingRepository
    BookingService --> PricingEngine
    BookingService ..> Booking : creates
    BookingService ..> Seat : calls lock/release
    BookingService ..> Ticket : generates

    SearchService --> MovieRepository
    SearchService --> ShowRepository
    SearchService --> TheatreRepository

    PaymentService --> IPaymentGateway
    PaymentService ..> Payment : creates
    PaymentService ..> Refund : creates

    AdminService --> MovieRepository
    AdminService --> TheatreRepository
    AdminService --> ShowRepository

    PricingEngine ..> Show : reads demand

    UPIGateway ..|> IPaymentGateway
    CardGateway ..|> IPaymentGateway
    WalletGateway ..|> IPaymentGateway
    NetBankingGateway ..|> IPaymentGateway
```

---

## LLD Principles

### SOLID

**S — Single Responsibility (SRP)**
Each class owns exactly one concern:
- `Show` holds show data only
- `PricingEngine` only computes prices
- `BookingService` manages booking lifecycle — it does not touch payment logic
- `PaymentService` manages payment lifecycle — it does not touch seat locking

**O — Open/Closed (OCP)**
Adding a new payment method requires zero changes to existing code. Create a new class (e.g., `ApplePayGateway`) that implements `IPaymentGateway`, register it in `Main`, and it's live.

**L — Liskov Substitution (LSP)**
`PaymentService` accepts any `IPaymentGateway`. Swapping `UPIGateway` for `CardGateway` never breaks the calling code.

**I — Interface Segregation (ISP)**
`IPaymentGateway` is kept lean — only `initiatePayment`, `processRefund`, `getStatus`, and `validate`. No unrelated methods.

**D — Dependency Inversion (DIP)**
High-level services (`BookingService`, `PaymentService`) depend on abstractions (`IPaymentGateway`, `BookingRepository`). Concrete implementations are injected via `Main`.

---

## Design Patterns

### Strategy Pattern — Payment
`PaymentService` holds a reference to `IPaymentGateway`. At runtime, `Main` injects the correct gateway based on the user's chosen payment method. Adding a new vendor = one new class, zero existing changes.

```
User selects UPI
       ↓
PaymentService.initiatePayment(booking, UPI)
       ↓
getGateway(UPI) → returns UPIGateway instance
       ↓
UPIGateway.initiatePayment(amount, details)
```

### Repository Pattern — Data Access
Repositories (`BookingRepository`, `MovieRepository`, etc.) isolate the data layer behind a clean interface. Currently backed by `ConcurrentHashMap`. Switching to MySQL or PostgreSQL means updating only the repository implementation — zero service layer changes.

### Transaction Script — Booking Atomicity
`BookingService.bookTickets()` is an all-or-nothing operation:

```
for each seatId in requested seats:
    try:
        seat.lock(userId)       ← atomic CAS on SeatStatus
        lockedSeats.add(seat)
    catch LockFailedException:
        for each s in lockedSeats:
            s.release()         ← rollback all acquired locks
        throw BookingFailedException
```

---

## Key Design Decisions

### Concurrent seat locking
`Seat.lock(userId)` performs an atomic compare-and-set: `AVAILABLE → LOCKED`. Only one thread can win. Losers receive a `LockFailedException` and the calling service rolls back all previously acquired locks in the same request.

`lockedUntil` is set to `now + 10 minutes`. A background scheduler calls `BookingService.expireBookings()` to release stale locks automatically.

Repositories use `ConcurrentHashMap` for safe concurrent read/write without bottlenecks. Critical seat-lock sections use a `synchronized` block or `ReentrantLock` on the individual `Seat` object.

### Dynamic pricing
```
finalPrice = basePrice × demandFactor + seatTypePremium

demandFactor  = bookedSeats / totalSeats
seatPremium   = GOLD → +₹100 | RECLINER → +₹200
surgeMultiplier applied when demandFactor > threshold (e.g. 0.8)
```

### Separate `Payment` and `Refund` entities
A `Booking` can have multiple `Payment` records (failed attempt + successful retry). A `Refund` has its own lifecycle (`INITIATED → PROCESSED`) independent of the original payment, with its own settlement timestamp. Merging them into `Booking` would lose retry history and make refund tracking ambiguous.

### One `Ticket` per seat
A booking for 3 seats produces 3 `Ticket` records. Each has its own QR code and is scanned independently at entry. This models real-world theatre ticketing correctly.

---

## Getting Started

### Prerequisites
- Java 17+
- Maven or Gradle

### Run

```bash
git clone https://github.com/your-username/movie-ticket-booking-lld.git
cd movie-ticket-booking-lld
mvn compile exec:java -Dexec.mainClass="Main"
```

### Sample CLI Flow

```
1. Select city: Mumbai
2. Browse movies → "Interstellar" (3 shows available)
3. Select show: Saturday 7:00 PM @ PVR Andheri - Screen 2
4. View seat map → choose B3 (Gold), B4 (Gold)
5. Confirm booking → Total: ₹520
6. Select payment: UPI
7. Enter UPI ID → Payment SUCCESS
8. Tickets issued: QR-A9F2, QR-B3C1
```

---

## Architecture Overview

```
CLI (Main.java)
     │
     ├── SearchService     ← Browse movies, theatres, shows, seat maps
     ├── BookingService    ← Lock seats → calculate price → create booking
     ├── PaymentService    ← Initiate payment via selected gateway → issue tickets
     └── AdminService      ← Add/manage movies, theatres, screens, shows
             │
     ┌───────┼───────────────────┐
     │       │                   │
 Repositories           Strategy (IPaymentGateway)
 (ConcurrentHashMap)    UPI | Card | Wallet | NetBanking
```

---