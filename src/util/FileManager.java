package util;

import exception.FileOperationException;
import model.Account;
import model.CurrentAccount;
import model.SavingsAccount;
import model.Transaction;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles file reading and writing for permanent storage.
 *
 * Data format:
 * accounts.txt:
 *   ACCOUNT|accountNumber|customerName|balance|accountType
 * transactions.txt:
 *   TX|transactionId|transactionType|amount|dateTime|sourceAccount|destinationAccount
 */
public class FileManager {

    public static final String DEFAULT_ACCOUNTS_FILE = "accounts.txt";
    public static final String DEFAULT_TRANSACTIONS_FILE = "transactions.txt";

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final File accountsFile;
    private final File transactionsFile;

    public FileManager(String accountsFilePath, String transactionsFilePath) {
        this.accountsFile = new File(accountsFilePath);
        this.transactionsFile = new File(transactionsFilePath);
    }

    public FileManager() {
        this(DEFAULT_ACCOUNTS_FILE, DEFAULT_TRANSACTIONS_FILE);
    }

    public Map<Integer, Account> loadAccounts() throws FileOperationException {
        Map<Integer, Account> accounts = new HashMap<>();

        if (!accountsFile.exists()) {
            return accounts;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(accountsFile), StandardCharsets.UTF_8))) {

            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (!line.startsWith("ACCOUNT|")) continue;

                String[] parts = line.split("\\|", -1);
                if (parts.length < 5) continue;

                int accountNumber = Integer.parseInt(parts[1].trim());
                String customerName = parts[2].trim();
                double balance = Double.parseDouble(parts[3].trim());
                String accountType = parts[4].trim();

                if (accountType.equalsIgnoreCase("SAVINGS")) {
                    accounts.put(accountNumber, new SavingsAccount(accountNumber, customerName, balance));
                } else if (accountType.equalsIgnoreCase("CURRENT")) {
                    accounts.put(accountNumber, new CurrentAccount(accountNumber, customerName, balance));
                }
            }

            return accounts;
        } catch (Exception e) {
            throw new FileOperationException("Failed to load accounts from file: " + accountsFile.getAbsolutePath(), e);
        }
    }

    public List<Transaction> loadTransactions() throws FileOperationException {
        List<Transaction> list = new ArrayList<>();

        if (!transactionsFile.exists()) {
            return list;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(transactionsFile), StandardCharsets.UTF_8))) {

            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (!line.startsWith("TX|")) continue;

                String[] parts = line.split("\\|", -1);
                if (parts.length < 7) continue;

                int transactionId = Integer.parseInt(parts[1].trim());
                String transactionType = parts[2].trim();
                double amount = Double.parseDouble(parts[3].trim());
                LocalDateTime dateTime = LocalDateTime.parse(parts[4].trim(), FORMATTER);
                int sourceAccount = Integer.parseInt(parts[5].trim());
                int destinationAccount = Integer.parseInt(parts[6].trim());

                list.add(new Transaction(transactionId, transactionType, amount, dateTime, sourceAccount, destinationAccount));
            }

            return list;
        } catch (Exception e) {
            throw new FileOperationException("Failed to load transactions from file: " + transactionsFile.getAbsolutePath(), e);
        }
    }

    public void saveAccounts(Map<Integer, Account> accounts) throws FileOperationException {
        try {
            File parent = accountsFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
        } catch (Exception ignored) {
            // no-op
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(accountsFile, false), StandardCharsets.UTF_8))) {

            for (Account acc : accounts.values()) {
                String line = "ACCOUNT|" + acc.getAccountNumber()
                        + "|" + acc.getCustomerName()
                        + "|" + acc.getBalance()
                        + "|" + acc.getAccountType();
                bw.write(line);
                bw.newLine();
            }
        } catch (Exception e) {
            throw new FileOperationException("Failed to save accounts to file: " + accountsFile.getAbsolutePath(), e);
        }
    }

    public void saveTransactions(List<Transaction> transactions) throws FileOperationException {
        try {
            File parent = transactionsFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
        } catch (Exception ignored) {
            // no-op
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(transactionsFile, false), StandardCharsets.UTF_8))) {

            for (Transaction tx : transactions) {
                String line = "TX|" + tx.getTransactionId()
                        + "|" + tx.getTransactionType()
                        + "|" + tx.getAmount()
                        + "|" + tx.getDateTime().format(FORMATTER)
                        + "|" + tx.getSourceAccount()
                        + "|" + tx.getDestinationAccount();
                bw.write(line);
                bw.newLine();
            }
        } catch (Exception e) {
            throw new FileOperationException("Failed to save transactions to file: " + transactionsFile.getAbsolutePath(), e);
        }
    }
}


