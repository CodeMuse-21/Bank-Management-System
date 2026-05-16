package service;

import exception.*;
import model.Account;
import model.CurrentAccount;
import model.SavingsAccount;
import model.Transaction;
import util.FileManager;


import java.time.LocalDateTime;
import java.util.*;

/**
 * Manages all banking operations.
 */
public class BankService {

    private final Map<Integer, Account> accounts = new HashMap<>();
    private final List<Transaction> transactions = new ArrayList<>();

    private final FileManager fileManager;
    private int nextTransactionId = 1;

    public BankService(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public BankService() {
        this(new FileManager());
    }

    /**
     * Load saved data from files.
     */
    public void loadData() throws FileOperationException {
        accounts.clear();
        transactions.clear();

        accounts.putAll(fileManager.loadAccounts());
        transactions.addAll(fileManager.loadTransactions());

        // Determine next transaction id.
        int max = 0;
        for (Transaction tx : transactions) {
            max = Math.max(max, tx.getTransactionId());
        }
        nextTransactionId = max + 1;
    }

    /**
     * Save all data to files.
     */
    public void saveAll() throws FileOperationException {
        fileManager.saveAccounts(accounts);
        fileManager.saveTransactions(transactions);
    }

public void createAccount(int accountNumber, String customerName, double openingBalance, String accountType)
            throws InvalidAmountException, MinimumBalanceException, InvalidChoiceException, FileOperationException {

        if (accounts.containsKey(accountNumber)) {
            // Reuse AccountNotFoundException? Better create choice invalid.
            throw new InvalidAmountException("Account number already exists.");
        }

        Account acc;
        if (accountType.equalsIgnoreCase("SAVINGS")) {
            SavingsAccount sa = new SavingsAccount(accountNumber, customerName, openingBalance);
            // Enforce minimum balance rule for opening balance.
            sa.validateMinimumBalanceAfterOperation(openingBalance);
            acc = sa;
        } else if (accountType.equalsIgnoreCase("CURRENT")) {
            acc = new CurrentAccount(accountNumber, customerName, openingBalance);
            acc.validateMinimumBalanceAfterOperation(openingBalance);
        } else {
            throw new InvalidChoiceException("Invalid account type.");
        }

        if (openingBalance <= 0) {
            throw new InvalidAmountException("Opening balance must be positive.");
        }

        accounts.put(accountNumber, acc);

        // Record transaction for creation as a deposit-like entry.
        recordTransaction("ACCOUNT_CREATE", openingBalance, accountNumber, -1);
        persistAfterUpdate();
    }

    public double deposit(int accountNumber, double amount) throws AccountNotFoundException, InvalidAmountException, FileOperationException {
        Account acc = accounts.get(accountNumber);
        if (acc == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }

        acc.deposit(amount);
        recordTransaction("DEPOSIT", amount, accountNumber, -1);
        persistAfterUpdate();
        return acc.getBalance();
    }

    public double withdraw(int accountNumber, double amount) throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException, FileOperationException {
        Account acc = accounts.get(accountNumber);
        if (acc == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }

        acc.withdraw(amount);
        recordTransaction("WITHDRAW", amount, accountNumber, -1);
        persistAfterUpdate();
        return acc.getBalance();
    }

    public void transferFunds(int sourceAccountNumber, int destinationAccountNumber, double amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException, FileOperationException {

        Account src = accounts.get(sourceAccountNumber);
        if (src == null) throw new AccountNotFoundException("Source account not found: " + sourceAccountNumber);

        Account dst = accounts.get(destinationAccountNumber);
        if (dst == null) throw new AccountNotFoundException("Destination account not found: " + destinationAccountNumber);

        if (amount <= 0) {
            throw new InvalidAmountException("Transfer amount must be positive.");
        }
        if (sourceAccountNumber == destinationAccountNumber) {
            throw new InvalidAmountException("Source and destination account cannot be the same.");
        }

        // Withdraw first so that failure doesn't affect the destination.
        src.withdraw(amount);
        // Deposit to destination (deposit only checks positive amount).
        dst.deposit(amount);

        recordTransaction("TRANSFER", amount, sourceAccountNumber, destinationAccountNumber);
        persistAfterUpdate();
    }

    public Account searchAccount(int accountNumber) throws AccountNotFoundException {
        Account acc = accounts.get(accountNumber);
        if (acc == null) throw new AccountNotFoundException("Account not found: " + accountNumber);
        return acc;
    }

    public double checkBalance(int accountNumber) throws AccountNotFoundException {
        return searchAccount(accountNumber).getBalance();
    }

    public void showAccountDetails(int accountNumber) throws AccountNotFoundException {
        searchAccount(accountNumber).displayAccountDetails();
    }

    public void showTransactionHistory() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }
        System.out.println("========== TRANSACTION HISTORY ==========");
        // Most recent first
        ListIterator<Transaction> it = transactions.listIterator(transactions.size());
        while (it.hasPrevious()) {
            it.previous().display();
        }
    }

    public void showTransactionHistoryForAccount(int accountNumber) {
        boolean found = false;
        System.out.println("========== TRANSACTIONS FOR ACCOUNT " + accountNumber + " ==========");
        for (Transaction tx : transactions) {
            if (tx.getSourceAccount() == accountNumber || tx.getDestinationAccount() == accountNumber) {
                tx.display();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No transactions for this account.");
        }
    }

    private void recordTransaction(String type, double amount, int sourceAccount, int destinationAccount) {
        Transaction tx = new Transaction(nextTransactionId++, type, amount, LocalDateTime.now(), sourceAccount, destinationAccount);
        transactions.add(tx);
    }

    private void persistAfterUpdate() throws FileOperationException {
        fileManager.saveAccounts(accounts);
        fileManager.saveTransactions(transactions);
    }
}


