package model;

import exception.InsufficientBalanceException;
import exception.InvalidAmountException;
import exception.MinimumBalanceException;

/**
 * Current account.
 * Demonstrates Polymorphism in withdrawal behavior.
 */
public class CurrentAccount extends Account {

    public CurrentAccount(int accountNumber, String customerName, double openingBalance) {
        super(accountNumber, customerName, openingBalance);
    }

    @Override
    public void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be positive.");
        }
        double potentialBalance = balance - amount;
        if (potentialBalance < 0) {
            throw new InsufficientBalanceException("Insufficient balance for withdrawal.");
        }
        // Current account minimum rule not enforced here (can be used for future enhancements).
        try {
            validateMinimumBalanceAfterOperation(potentialBalance);
        } catch (MinimumBalanceException e) {
            // For current account, this exception should not occur.
            throw new InsufficientBalanceException(e.getMessage());
        }
        balance = potentialBalance;
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }

    @Override
    public void validateMinimumBalanceAfterOperation(double potentialBalance) throws MinimumBalanceException {
        // No minimum constraint for current account in this project.
        if (potentialBalance < 0) {
            throw new MinimumBalanceException("Current account balance cannot be negative.");
        }
    }
}

