# 🏦 Bank Management System

A **console-based Bank Management System** built using **Core Java** with a strong focus on **Object-Oriented Programming (OOP)** principles, custom exception handling, the **Collections Framework**, and **File Handling** for permanent data storage.

> Designed as a college mini-project. Perfect for demonstrating OOP concepts, exception handling, and file I/O in Java.

---

## 📋 Features

1. **Create Account** – Create Savings or Current accounts with opening balance.
2. **Deposit Money** – Deposit funds into any existing account.
3. **Withdraw Money** – Withdraw funds with business rule enforcement.
4. **Transfer Funds** – Transfer money between two accounts.
5. **Check Balance** – Query current balance of any account.
6. **Search Account** – Find account details by account number.
7. **View Account Details** – Display full account information.
8. **View Transaction History** – See all transactions or filter by account.
9. **Minimum Balance Rule** – Savings accounts enforce a minimum balance (default: ₹1000).
10. **File Persistence** – All accounts and transactions are saved to text files and reloaded on startup.
11. **Exit System** – Gracefully saves all data and exits.

---

## 🏗️ Project Structure

```
Bank-Management-System/
│
├── src/
│   ├── exception/
│   │   ├── AccountNotFoundException.java
│   │   ├── FileOperationException.java
│   │   ├── InsufficientBalanceException.java
│   │   ├── InvalidAmountException.java
│   │   ├── InvalidChoiceException.java
│   │   └── MinimumBalanceException.java
│   │
│   ├── main/
│   │   └── BankManagementSystem.java
│   │
│   ├── model/
│   │   ├── Account.java            (abstract base class)
│   │   ├── CurrentAccount.java     (extends Account)
│   │   ├── SavingsAccount.java     (extends Account, min balance rule)
│   │   └── Transaction.java        (transaction record POJO)
│   │
│   ├── service/
│   │   └── BankService.java        (core business logic)
│   │
│   └── util/
│       └── FileManager.java        (file read/write operations)
│
├── bin/                             (compiled .class files)
├── accounts.txt                     (persisted account data)
├── transactions.txt                 (persisted transaction data)
└── README.md
```

---

## 🧠 OOP Concepts Demonstrated

| Concept        | Implementation |
|----------------|----------------|
| **Encapsulation** | Private fields with public getters in `Account.java` |
| **Inheritance**   | `SavingsAccount` and `CurrentAccount` extend `Account` |
| **Abstraction**   | Abstract methods in `Account` (`withdraw`, `getAccountType`, etc.) |
| **Polymorphism**  | `withdraw()` behaves differently in Savings vs Current accounts |

---

## ⚙️ Technology Stack

- **Language:** Java (JDK 8+)
- **Data Structures:** `HashMap<Integer, Account>` for accounts, `ArrayList<Transaction>` for transaction history
- **Exception Handling:** 6 custom exception classes for business rules and file errors
- **File I/O:** Text file persistence using `BufferedReader` / `BufferedWriter` with UTF-8 encoding

---

## 🚀 How to Run

### Prerequisites
- Java Development Kit (JDK) 8 or higher installed
- `javac` and `java` available in your system PATH

### Steps

```bash
# 1. Navigate to the project root
cd Bank-Management-System

# 2. Clean and recreate the bin directory
rmdir /s /q bin 2>nul
mkdir bin

# 3. Compile all Java files
javac -d bin -sourcepath src src/exception/*.java src/model/*.java src/service/*.java src/util/*.java src/main/*.java

# 4. Run the application
java -cp bin main.BankManagementSystem
```

> **Note on Windows:** If you encounter PowerShell redirection issues, run the commands in **Command Prompt (cmd.exe)** instead.

---

## 📖 How to Use

1. **Start the program** – Data is automatically loaded from `accounts.txt` and `transactions.txt`.
2. **Main menu** appears with 11 options.
3. **Enter a number (1–11)** to perform the desired operation.
4. Follow on-screen prompts to enter account numbers, amounts, etc.
5. **Exit (option 11)** to save all data and quit.

### Menu Options

```
========== BANK MANAGEMENT SYSTEM ==========
1. Create account
2. Deposit money
3. Withdraw money
4. Transfer funds
5. Check balance
6. Search account by account number
7. View account details
8. View transaction history
9. Apply minimum balance rules
10. Save data now
11. Exit system
=============================================
```

---

## 📁 File Storage Format

### accounts.txt
```
ACCOUNT|accountNumber|customerName|balance|accountType
```
Example:
```
ACCOUNT|1001|Alice|5000.0|SAVINGS
ACCOUNT|1002|Bob|3000.0|CURRENT
```

### transactions.txt
```
TX|transactionId|transactionType|amount|dateTime|sourceAccount|destinationAccount
```
Example:
```
TX|1|ACCOUNT_CREATE|5000.0|2025-01-15T10:30:00|1001|-1
TX|2|DEPOSIT|2000.0|2025-01-15T11:00:00|1001|-1
TX|3|TRANSFER|1000.0|2025-01-15T12:00:00|1001|1002
```

---

## ⚠️ Business Rules

| Rule | Enforcement |
|------|-------------|
| **Minimum Balance (Savings)** | Savings accounts must maintain at least ₹1000 balance at all times |
| **Positive Amount** | Deposit, withdrawal, and transfer amounts must be > 0 |
| **Sufficient Balance** | Withdrawal fails if balance is insufficient after minimum balance check |
| **Account Existence** | Transfers and searches validate both source and destination accounts exist |
| **Same Account Transfer** | Source and destination cannot be the same account |

---

## 🛡️ Exception Classes

| Exception | When Thrown |
|-----------|-------------|
| `InvalidAmountException` | Deposit/withdrawal amount is ≤ 0 |
| `InsufficientBalanceException` | Insufficient funds for withdrawal/transfer |
| `MinimumBalanceException` | Savings account would drop below minimum balance |
| `AccountNotFoundException` | Account number not found during search/operation |
| `InvalidChoiceException` | Invalid menu option selected |
| `FileOperationException` | File read/write failure |

---

## 📚 What I Learned

- Designing and implementing an **abstract class hierarchy** with shared and overridden behavior
- Using **HashMap** for O(1) account lookups and **ArrayList** for ordered transaction history
- Creating **meaningful custom exceptions** that map to real business rules
- Reading and writing structured text files for **data persistence**
- Building a **menu-driven console application** with input validation and user-friendly error messages

---

## 🎓 Ideal For

- College mini-projects and semester submissions
- Java lab assignments demonstrating OOP
- Learning file handling and collections in a real-world scenario
- Viva preparation – clearly structured, well-commented code
