package com.oyster.service;

import com.oyster.exception.InsufficientBalanceException;
import com.oyster.model.Journey;
import com.oyster.model.JourneyType;
import com.oyster.model.Station;
import com.oyster.model.Transaction;
import com.oyster.repository.InMemoryRepository;

import java.util.List;

/**
 * Core application logic — orchestrates tap-in, tap-out, and bus journeys.
 *
 * Tap-in:  the maximum fare is deducted immediately so a passenger who
 *          never taps out is always charged the maximum.
 * Tap-out: the real fare is calculated and the overpayment refunded.
 * Bus:     flat rate, no tap-out needed.
 */
public class OysterService {

    private final InMemoryRepository repository;
    private final FareCalculatorService fareCalculator;

    private Journey currentJourney;

    public OysterService(InMemoryRepository repository, FareCalculatorService fareCalculator) {
        this.repository = repository;
        this.fareCalculator = fareCalculator;
    }

    // ------------------------------------------------------------------ card

    public void topUp(double amount) {
        repository.getCard().topUp(amount);
        repository.addTransaction(new Transaction(null, amount, "Top-up"));
    }

    public double getBalance() {
        return repository.getCard().getBalance();
    }

    public List<Transaction> getTransactions() {
        return repository.getTransactions();
    }

    // ------------------------------------------------------------------ tube

    public void touchIn(Station station) {
        if (currentJourney != null) {
            // Previous journey was never completed — max fare already charged, just reset.
            currentJourney = null;
        }

        repository.getCard().deduct(FareCalculatorService.MAX_FARE);
        currentJourney = new Journey(station, JourneyType.TUBE);
    }

    public double touchOut(Station destination) {
        if (currentJourney == null) {
            throw new IllegalStateException("No active journey to complete.");
        }

        double actualFare = fareCalculator.calculateFare(currentJourney.getSource(), destination);

        // Refund the max fare, then charge the real fare
        repository.getCard().topUp(FareCalculatorService.MAX_FARE);
        repository.getCard().deduct(actualFare);

        String desc = "Tube: " + currentJourney.getSource() + " → " + destination;
        repository.addTransaction(new Transaction(JourneyType.TUBE, actualFare, desc));

        currentJourney = null;
        return actualFare;
    }

    // ------------------------------------------------------------------ bus

    public void takeBus() {
        repository.getCard().deduct(FareCalculatorService.BUS_FARE);
        repository.addTransaction(new Transaction(JourneyType.BUS, FareCalculatorService.BUS_FARE, "Bus journey"));
    }

    // ------------------------------------------------------------------ state

    public boolean hasActiveJourney() {
        return currentJourney != null;
    }
}
