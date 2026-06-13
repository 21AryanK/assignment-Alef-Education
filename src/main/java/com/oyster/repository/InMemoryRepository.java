package com.oyster.repository;

import com.oyster.model.OysterCard;
import com.oyster.model.Transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds all in-memory state: the card and its transaction history.
 * In a real system this would be backed by a database.
 */
public class InMemoryRepository {

    private final OysterCard card;
    private final List<Transaction> transactions = new ArrayList<>();

    public InMemoryRepository(double initialBalance) {
        this.card = new OysterCard(initialBalance);
    }

    public OysterCard getCard() {
        return card;
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }
}
