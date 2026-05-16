package model;

import exception.InsufficientBalanceException;
import exception.InvalidAmountException;
import java.time.LocalDateTime;

/**
 * Abstract base class for all account types.
 * Demonstrates Encapsulation + Abstraction.
 */
public abstract class Account {
    private final int accountNumber;
    private final String customerName;
    protected double balance;

    protected Account(int accountNumber, String customerName, double openingBalance) {
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.balance = openingBalance;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public double getBalance() {
        return balance;
    }

    /**
     * Deposit money into account.
     */
    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be positive.");
        }
        balance += amount;
    }

    /**
     * Withdraw money from account.
     * Implemented differently by each account type.
     */
    public abstract void withdraw(double amount)
            throws InvalidAmountException, InsufficientBalanceException;

    /**
     * Display full account details.
     */
    public void displayAccountDetails() {
        System.out.println("-------------------------------------");
        System.out.println("Account Number : " + accountNumber);
        System.out.println("Customer Name  : " + customerName);
        System.out.println("Account Type   : " + getAccountType());
        System.out.println("Current Balance: " + String.format("%.2f", balance));
        System.out.println("-------------------------------------");
    }

    /**
     * Used for persistence.
     */
    public abstract String getAccountType();

    /**
     * Validate if minimum rules are met after operations.
     */
    public abstract void validateMinimumBalanceAfterOperation(double potentialBalance)
throws exception.MinimumBalanceException;


    /**
     * Helper to record transaction date-time.
     */
    public LocalDateTime now() {
        return LocalDateTime.now();
    }
}

