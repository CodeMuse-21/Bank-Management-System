package main;

import exception.*;
import java.util.Scanner;
import model.Account;
import service.BankService;
import util.FileManager;


public class BankManagementSystem {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        BankService service = new BankService(new FileManager(FileManager.DEFAULT_ACCOUNTS_FILE, FileManager.DEFAULT_TRANSACTIONS_FILE));

        try {
            service.loadData();
        } catch (FileOperationException e) {
            System.out.println("Warning: Could not load saved data. Starting fresh.");
            System.out.println(e.getMessage());
        }

        while (true) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> handleCreateAccount(service);
                    case 2 -> handleDeposit(service);
                    case 3 -> handleWithdraw(service);
                    case 4 -> handleTransfer(service);
                    case 5 -> handleCheckBalance(service);
                    case 6 -> handleSearchAccount(service);
                    case 7 -> handleViewAccountDetails(service);
                    case 8 -> handleViewTransactionHistory(service);
                    case 9 -> System.out.println("Minimum balance rules are enforced automatically for Savings Accounts (during create/withdraw).");
                    case 10 -> {
                        try {
                            service.saveAll();
                            System.out.println("Data saved successfully.");
                        } catch (FileOperationException e) {
                            System.out.println("Save failed: " + e.getMessage());
                        }
                    }
                    case 11 -> {
                        try {
                            service.saveAll();
                        } catch (FileOperationException e) {
                            System.out.println("Final save failed: " + e.getMessage());
                        }
                        System.out.println("Exiting system. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Choose between 1 and 11.");
                }
            } catch (MinimumBalanceException | InvalidAmountException | InsufficientBalanceException | InvalidChoiceException e) {
                System.out.println("Operation failed: " + e.getMessage());
            } catch (AccountNotFoundException e) {
                System.out.println("Account not found: " + e.getMessage());
            } catch (FileOperationException e) {
                System.out.println("File error: " + e.getMessage());
            }
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== BANK MANAGEMENT SYSTEM ==========");
        System.out.println("1. Create account");
        System.out.println("2. Deposit money");
        System.out.println("3. Withdraw money");
        System.out.println("4. Transfer funds");
        System.out.println("5. Check balance");
        System.out.println("6. Search account by account number");
        System.out.println("7. View account details");
        System.out.println("8. View transaction history");
        System.out.println("9. Apply minimum balance rules");
        System.out.println("10. Save data now");
        System.out.println("11. Exit system");
        System.out.println("=============================================");
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter an integer.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private static void handleCreateAccount(BankService service) throws InvalidAmountException, MinimumBalanceException, InvalidChoiceException, FileOperationException {

        int accountNumber = readInt("Enter account number: ");
        System.out.print("Enter customer name: ");
        String customerName = scanner.nextLine().trim();
        double openingBalance = readDouble("Enter opening balance: ");
        System.out.print("Enter account type (SAVINGS/CURRENT): ");
        String accountType = scanner.nextLine().trim();

        service.createAccount(accountNumber, customerName, openingBalance, accountType);
        System.out.println("Account created successfully.");
    }

    private static void handleDeposit(BankService service) throws AccountNotFoundException, InvalidAmountException, FileOperationException {
        int accountNumber = readInt("Enter account number: ");
        double amount = readDouble("Enter deposit amount: ");
        double newBalance = service.deposit(accountNumber, amount);
        System.out.println("Deposit successful. New balance: " + String.format("%.2f", newBalance));
    }

    private static void handleWithdraw(BankService service) throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException, FileOperationException {
        int accountNumber = readInt("Enter account number: ");
        double amount = readDouble("Enter withdraw amount: ");
        double newBalance = service.withdraw(accountNumber, amount);
        System.out.println("Withdraw successful. New balance: " + String.format("%.2f", newBalance));
    }

    private static void handleTransfer(BankService service) throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException, FileOperationException {
        int src = readInt("Enter source account number: ");
        int dst = readInt("Enter destination account number: ");
        double amount = readDouble("Enter transfer amount: ");

        service.transferFunds(src, dst, amount);
        System.out.println("Transfer successful.");
    }

    private static void handleCheckBalance(BankService service) throws AccountNotFoundException {
        int accountNumber = readInt("Enter account number: ");
        double balance = service.checkBalance(accountNumber);
        System.out.println("Current balance: " + String.format("%.2f", balance));
    }

    private static void handleSearchAccount(BankService service) throws AccountNotFoundException {
        int accountNumber = readInt("Enter account number to search: ");
        Account acc = service.searchAccount(accountNumber);
        System.out.println("Account found: ");
        System.out.println("Customer Name: " + acc.getCustomerName());
        System.out.println("Account Type  : " + acc.getAccountType());
        System.out.println("Balance       : " + String.format("%.2f", acc.getBalance()));
    }

    private static void handleViewAccountDetails(BankService service) throws AccountNotFoundException {
        int accountNumber = readInt("Enter account number: ");
        service.showAccountDetails(accountNumber);
    }

    private static void handleViewTransactionHistory(BankService service) {
        System.out.println("1. View all transactions");
        System.out.println("2. View transactions for a specific account");
        int tChoice = readInt("Enter choice: ");

        switch (tChoice) {
            case 1 -> service.showTransactionHistory();
            case 2 -> {
                int accountNumber = readInt("Enter account number: ");
                service.showTransactionHistoryForAccount(accountNumber);
            }
            default -> System.out.println("Invalid choice.");
        }
    }
}

