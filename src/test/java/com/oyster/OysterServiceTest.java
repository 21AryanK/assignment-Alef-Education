package com.oyster;

import com.oyster.exception.InsufficientBalanceException;
import com.oyster.model.Station;
import com.oyster.repository.InMemoryRepository;
import com.oyster.service.FareCalculatorService;
import com.oyster.service.OysterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OysterService")
class OysterServiceTest {

    private FareCalculatorService fareCalc;
    private OysterService service;

    @BeforeEach
    void setUp() {
        fareCalc = new FareCalculatorService();
        service  = new OysterService(new InMemoryRepository(30.00), fareCalc);
    }

    // ------------------------------------------------------------------ Fares

    @Nested
    @DisplayName("Fare calculation")
    class FareTests {

        @Test
        @DisplayName("Holborn → Earl's Court = £2.50  (zone 1 only, customer-favoured)")
        void holbornToEarlsCourt() {
            assertEquals(2.50, fareCalc.calculateFare(Station.HOLBORN, Station.EARLS_COURT));
        }

        @Test
        @DisplayName("Arsenal → Wimbledon = £2.25  (two zones excl. zone 1)")
        void arsenalToWimbledon() {
            assertEquals(2.25, fareCalc.calculateFare(Station.ARSENAL, Station.WIMBLEDON));
        }

        @Test
        @DisplayName("Wimbledon → Aldgate = £3.20  (3+ zones)")
        void wimbledonToAldgate() {
            assertEquals(3.20, fareCalc.calculateFare(Station.WIMBLEDON, Station.ALDGATE));
        }

        @Test
        @DisplayName("Hammersmith → Holborn = £3.00  (two zones incl. zone 1)")
        void hammersmithToHolborn() {
            assertEquals(3.00, fareCalc.calculateFare(Station.HAMMERSMITH, Station.HOLBORN));
        }

        @Test
        @DisplayName("Arsenal → Hammersmith = £2.00  (one zone outside zone 1)")
        void arsenalToHammersmith() {
            assertEquals(2.00, fareCalc.calculateFare(Station.ARSENAL, Station.HAMMERSMITH));
        }

        @Test
        @DisplayName("Holborn → Aldgate = £2.50  (zone 1 only)")
        void holbornToAldgate() {
            assertEquals(2.50, fareCalc.calculateFare(Station.HOLBORN, Station.ALDGATE));
        }

        @Test
        @DisplayName("Earl's Court → Hammersmith = £2.00  (customer-favoured, not £2.50)")
        void earlsCourtToHammersmith() {
            assertEquals(2.00, fareCalc.calculateFare(Station.EARLS_COURT, Station.HAMMERSMITH));
        }
    }

    // ------------------------------------------------------------------ Tube touch-in/out

    @Nested
    @DisplayName("Tube journey")
    class TubeTests {

        @Test
        @DisplayName("Touch-in deducts the maximum fare (£3.20)")
        void touchInDeductsMaxFare() {
            service.touchIn(Station.HOLBORN);
            assertEquals(26.80, service.getBalance(), 0.001);
        }

        @Test
        @DisplayName("Touch-out adjusts to the real fare (Holborn → Aldgate = £2.50)")
        void touchOutAdjustsFare() {
            service.touchIn(Station.HOLBORN);
            double fare = service.touchOut(Station.ALDGATE);
            assertEquals(2.50, fare, 0.001);
            assertEquals(27.50, service.getBalance(), 0.001);
        }

        @Test
        @DisplayName("No touch-out → customer is charged the maximum fare")
        void noTouchOutChargesMax() {
            service.touchIn(Station.HOLBORN);
            // Deliberately not calling touchOut
            assertEquals(26.80, service.getBalance(), 0.001);
        }

        @Test
        @DisplayName("Touch-out with no active journey throws IllegalStateException")
        void touchOutWithNoJourneyThrows() {
            assertThrows(IllegalStateException.class, () -> service.touchOut(Station.HOLBORN));
        }
    }

    // ------------------------------------------------------------------ Bus

    @Nested
    @DisplayName("Bus journey")
    class BusTests {

        @Test
        @DisplayName("Bus journey costs £1.80 flat")
        void busFlatFare() {
            service.takeBus();
            assertEquals(28.20, service.getBalance(), 0.001);
        }

        @Test
        @DisplayName("Multiple bus journeys each cost £1.80")
        void multipleBusJourneys() {
            service.takeBus();
            service.takeBus();
            assertEquals(26.40, service.getBalance(), 0.001);
        }
    }

    // ------------------------------------------------------------------ Card

    @Nested
    @DisplayName("Card balance")
    class CardTests {

        @Test
        @DisplayName("Top-up adds to the balance")
        void topUp() {
            service.topUp(10.00);
            assertEquals(40.00, service.getBalance(), 0.001);
        }

        @Test
        @DisplayName("Deducting more than the balance throws InsufficientBalanceException")
        void insufficientBalance() {
            OysterService broke = new OysterService(new InMemoryRepository(1.00), fareCalc);
            assertThrows(InsufficientBalanceException.class, () -> broke.touchIn(Station.HOLBORN));
        }
    }

    // ------------------------------------------------------------------ Full scenario

    @Nested
    @DisplayName("Full scenario")
    class ScenarioTest {

        @Test
        @DisplayName("£30 load → 3 trips → £23.70 remaining")
        void requiredScenario() {
            // Tube: Holborn → Earl's Court (£2.50)
            service.touchIn(Station.HOLBORN);
            service.touchOut(Station.EARLS_COURT);

            // Bus: Earl's Court → Chelsea (£1.80)
            service.takeBus();

            // Tube: Earl's Court → Hammersmith (£2.00)
            service.touchIn(Station.EARLS_COURT);
            service.touchOut(Station.HAMMERSMITH);

            assertEquals(23.70, service.getBalance(), 0.001);
        }

        @Test
        @DisplayName("Three completed journeys produce three transaction records")
        void transactionHistoryRecorded() {
            service.touchIn(Station.HOLBORN);
            service.touchOut(Station.EARLS_COURT);
            service.takeBus();
            service.touchIn(Station.EARLS_COURT);
            service.touchOut(Station.HAMMERSMITH);

            // top-up at construction doesn't go through service.topUp(), so 3 journey transactions
            assertEquals(3, service.getTransactions().size());
        }
    }
}
