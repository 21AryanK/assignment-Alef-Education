package com.oyster.model;

import java.time.LocalDateTime;

public class Transaction {

    private final JourneyType type;
    private final double amount;
    private final String description;
    private final LocalDateTime timestamp;

    public Transaction(JourneyType type, double amount, String description) {
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.timestamp = LocalDateTime.now();
    }

    public JourneyType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s  £%.2f", timestamp, description, amount);
    }
}
