package atm;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class BankAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String accountNumber; // immutable once created
    private String ownerName;
    private String pin; // stored in plain for simplicity (use hashing in real-world)
    private double balance;
    private final List<TransactionRecord> transactions = new ArrayList<>();

    public BankAccount(String accountNumber, String ownerName, String pin, double initialBalance) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.pin = pin;
        this.balance = initialBalance;
    }

    // Encapsulation - getters/setters
    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public void setPin(String pin) { this.pin = pin; }
    public boolean validatePin(String attempt) { return this.pin.equals(attempt); }
    public double getBalance() { return balance; }

    protected void changeBalance(double amount) { this.balance += amount; } // internal use

    public List<TransactionRecord> getTransactions() { return transactions; }

    // Abstraction - concrete and abstract methods
    public abstract void deposit(double amount) throws IllegalArgumentException;
    public abstract void withdraw(double amount) throws IllegalArgumentException, atm.exceptions.InsufficientBalanceException;

    // helper to record transaction
    public void addTransaction(TransactionRecord record) {
        transactions.add(record);
    }

    @Override
    public String toString() {
        return String.format("[%s] Owner:%s Balance:%.2f Type:%s",
                accountNumber, ownerName, balance, this.getClass().getSimpleName());
    }
}
