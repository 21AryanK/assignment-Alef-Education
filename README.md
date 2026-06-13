# Oyster Card

A layered Java implementation of the London Oyster card fare system.

## Requirements

- Java 17+
- Maven 3.6+

## Running the scenario

```bash
mvn compile exec:java -Dexec.mainClass=com.oyster.Main
```

Or build and run the jar:

```bash
mvn package -DskipTests
java -jar target/oyster-card-1.0-SNAPSHOT.jar
```

Expected output:

```
=== Oyster Card System ===

POST /card/topup?amount=30                    → {balance=30.0}

// Journey 1: Tube  Holborn → Earl's Court
POST /journey/touch-in/HOLBORN                → {message=Journey started from HOLBORN}
POST /journey/touch-out/EARLS_COURT           → {fare=2.5, balance=27.5}

// Journey 2: Bus   328 Earl's Court → Chelsea
POST /journey/bus                             → {fare=1.8, balance=25.7}

// Journey 3: Tube  Earl's Court → Hammersmith
POST /journey/touch-in/EARLS_COURT            → {message=Journey started from EARLS_COURT}
POST /journey/touch-out/HAMMERSMITH           → {fare=2.0, balance=23.7}

GET /card/balance                             → {balance=23.7}

Expected: £23.70  (£30.00 - £2.50 - £1.80 - £2.00)
```

## Running the tests

```bash
mvn test
```

## Project structure

```
src/
  main/java/com/oyster/
    Main.java                            # Wires dependencies, runs the scenario
    controller/
      OysterController.java              # REST-style endpoint methods
    service/
      OysterService.java                 # Touch-in / touch-out / bus logic
      FareCalculatorService.java         # Zone-based fare calculation
    repository/
      InMemoryRepository.java            # In-memory card + transaction store
    model/
      OysterCard.java                    # Card balance (BigDecimal internally)
      Station.java                       # Stations and their zone sets
      Journey.java                       # Active journey: source + type
      Transaction.java                   # Completed journey record
      JourneyType.java                   # TUBE or BUS
    exception/
      InsufficientBalanceException.java

  test/java/com/oyster/
    OysterServiceTest.java               # Fare table, tap lifecycle, full scenario
```

## Design notes

**Controller layer** routes requests (simulating HTTP endpoints) to `OysterService`
without containing any business logic of its own.

**Tap-in / tap-out model** — touch-in charges the maximum fare (£3.20) upfront.
Touch-out calculates the real fare, refunds the max, and charges the actual amount.
A passenger who never touches out is charged the maximum, as per the spec.

**Customer-favoured fares** — stations spanning multiple zones (Earl's Court: zones 1 & 2)
are evaluated across all zone-pair combinations; the cheapest result wins.
No special-casing: it falls out naturally from the nested loop in `FareCalculatorService`.

**Money precision** — `OysterCard` stores balance as `BigDecimal` internally to avoid
floating-point drift, exposing it as `double` to keep the API surface simple.
