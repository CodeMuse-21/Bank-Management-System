package model;

import java.time.LocalDateTime;

/**
 * Stores transaction details.
 */
public class Transaction {
    private final int transactionId;
    private final String transactionType;
    private final double amount;
    private final LocalDateTime dateTime;
    private final int sourceAccount;
    private final int destinationAccount;

    public Transaction(int transactionId,
                       String transactionType,
                       double amount,
                       LocalDateTime dateTime,
                       int sourceAccount,
                       int destinationAccount) {
        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.dateTime = dateTime;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public int getSourceAccount() {
        return sourceAccount;
    }

    public int getDestinationAccount() {
        return destinationAccount;
    }

    /** Used for displaying transaction history. */
    public void display() {
        System.out.println("-------------------------------------");
        System.out.println("Transaction ID     : " + transactionId);
        System.out.println("Transaction Type   : " + transactionType);
        System.out.println("Amount             : " + String.format("%.2f", amount));
        System.out.println("Date-Time         : " + dateTime);
        System.out.println("Source Account    : " + sourceAccount);
        System.out.println("Destination Acc.  : " + destinationAccount);
        System.out.println("-------------------------------------");
    }
}

