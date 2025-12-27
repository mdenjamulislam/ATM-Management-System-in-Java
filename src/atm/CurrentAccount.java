package atm;

import atm.exceptions.InsufficientBalanceException;

public class CurrentAccount extends BankAccount {
    private static final long serialVersionUID = 1L;
    private double overdraftLimit;

    public CurrentAccount(String accountNumber, String ownerName, String pin, double initialBalance, double overdraftLimit) {
        super(accountNumber, ownerName, pin, initialBalance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive.");
        changeBalance(amount);
        addTransaction(new TransactionRecord(getAccountNumber(), "DEPOSIT", amount));
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= 0) throw new IllegalArgumentException("Withdraw must be positive.");
        if (getBalance() + overdraftLimit < amount) throw new InsufficientBalanceException("Exceeded overdraft limit.");
        changeBalance(-amount);
        addTransaction(new TransactionRecord(getAccountNumber(), "WITHDRAW", -amount));
    }
}
