package model;

import exception.InsufficientBalanceException;
import exception.InvalidAmountException;
import exception.MinimumBalanceException;

/**
 * Savings account.
 * Demonstrates Inheritance + Business rule enforcement.
 */
public class SavingsAccount extends Account {

    public static final double DEFAULT_MINIMUM_BALANCE = 1000.0;
    private final double minimumBalance;

    public SavingsAccount(int accountNumber, String customerName, double openingBalance) {
        this(accountNumber, customerName, openingBalance, DEFAULT_MINIMUM_BALANCE);
    }

    public SavingsAccount(int accountNumber, String customerName, double openingBalance, double minimumBalance) {
        super(accountNumber, customerName, openingBalance);
        this.minimumBalance = minimumBalance;
    }

    public double getMinimumBalance() {
        return minimumBalance;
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

        // Enforce minimum balance rule
        try {
            validateMinimumBalanceAfterOperation(potentialBalance);
        } catch (MinimumBalanceException e) {
            // Minimum balance violation should behave like an insufficient funds rule from the user's view.
            throw new InsufficientBalanceException(e.getMessage());
        }

        balance = potentialBalance;
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    @Override
    public void validateMinimumBalanceAfterOperation(double potentialBalance) throws MinimumBalanceException {
        if (potentialBalance < minimumBalance) {
            throw new MinimumBalanceException(
                    "Savings account must maintain minimum balance of " + String.format("%.2f", minimumBalance));
        }
    }
}

