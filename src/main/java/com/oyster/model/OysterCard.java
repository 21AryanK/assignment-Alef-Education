package com.oyster.model;

import com.oyster.exception.InsufficientBalanceException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class OysterCard {

    private BigDecimal balance;

    public OysterCard(double initialBalance) {
        this.balance = toBD(initialBalance);
    }

    public void topUp(double amount) {
        balance = balance.add(toBD(amount));
    }

    public void deduct(double amount) {
        BigDecimal toDeduct = toBD(amount);
        if (balance.compareTo(toDeduct) < 0) {
            throw new InsufficientBalanceException(
                "Insufficient balance. Current: £" + balance + ", required: £" + toDeduct
            );
        }
        balance = balance.subtract(toDeduct);
    }

    public double getBalance() {
        return balance.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private BigDecimal toBD(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
