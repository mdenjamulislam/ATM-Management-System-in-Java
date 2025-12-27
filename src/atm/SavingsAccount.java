package atm;

import atm.exceptions.InsufficientBalanceException;

public class SavingsAccount extends BankAccount {
    private static final long serialVersionUID = 1L;
    private double interestRate; // example additional property

    public SavingsAccount(String accountNumber, String ownerName, String pin, double initialBalance, double interestRate) {
        super(accountNumber, ownerName, pin, initialBalance);
        this.interestRate = interestRate;
    }

    @Override
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");
        changeBalance(amount);
        addTransaction(new TransactionRecord(getAccountNumber(), "DEPOSIT", amount));
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= 0) throw new IllegalArgumentException("Withdraw amount must be positive.");
        if (getBalance() < amount) throw new InsufficientBalanceException("Not enough balance.");
        changeBalance(-amount);
        addTransaction(new TransactionRecord(getAccountNumber(), "WITHDRAW", -amount));
    }

    public void addInterest() {
        double interest = getBalance() * interestRate;
        changeBalance(interest);
        addTransaction(new TransactionRecord(getAccountNumber(), "INTEREST", interest));
    }
}
