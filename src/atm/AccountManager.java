package atm;

import atm.exceptions.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class AccountManager {
    private final Repository<BankAccount> repo;
    private final AtomicInteger accountCounter = new AtomicInteger(1000);

    public AccountManager() {
        this.repo = new Repository<>("accounts.db");
    }

    // load persisted accounts
    public void load() {
        List<BankAccount> loaded = repo.loadAll();
        if (loaded != null) {
            for (BankAccount a : loaded) {
                repo.save(a); // restore into map
            }
            System.out.println("Loaded " + loaded.size() + " accounts from storage.");
        } else {
            System.out.println("No persisted data found; starting fresh.");
        }
    }

    public void save() {
        repo.persistAll();
    }

    // Interactive registration
    public void registerInteractive(Scanner sc) {
        System.out.print("Owner name: ");
        String name = sc.nextLine();
        System.out.print("Choose pin (4 digits): ");
        String pin = sc.nextLine();
        System.out.print("Account type (S=Saving, C=Current): ");
        String type = sc.nextLine().trim().toUpperCase();
        System.out.print("Initial deposit: ");
        double deposit = Double.parseDouble(sc.nextLine());
        String accNum = generateAccountNumber();
        BankAccount account;
        if ("C".equals(type)) {
            System.out.print("Overdraft limit: ");
            double od = Double.parseDouble(sc.nextLine());
            account = new CurrentAccount(accNum, name, pin, deposit, od);
        } else {
            System.out.print("Interest rate (e.g., 0.02): ");
            double ir = Double.parseDouble(sc.nextLine());
            account = new SavingsAccount(accNum, name, pin, deposit, ir);
        }
        repo.save(account);
        System.out.println("Account created. Account Number: " + accNum);
    }

    private String generateAccountNumber() {
        return "AC" + accountCounter.getAndIncrement();
    }

    // Interactive login
    public void loginInteractive(Scanner sc) throws AccountNotFoundException, InvalidPinException {
        System.out.print("Account number: ");
        String acc = sc.nextLine();
        BankAccount account = repo.find(acc);
        if (account == null) throw new AccountNotFoundException("Account not found.");
        System.out.print("Enter PIN: ");
        String pin = sc.nextLine();
        if (!account.validatePin(pin)) throw new InvalidPinException("Invalid PIN.");
        userMenu(sc, account);
    }

    private void userMenu(Scanner sc, BankAccount account) {
        System.out.println("Welcome, " + account.getOwnerName());
        while (true) {
            System.out.println("\n1. Balance\n2. Deposit\n3. Withdraw\n4. Transactions\n5. Logout");
            System.out.print("Choice: ");
            String c = sc.nextLine();
            try {
                switch (c) {
                    case "1" -> System.out.println("Balance: " + account.getBalance());
                    case "2" -> {
                        System.out.print("Amount to deposit: ");
                        double amt = Double.parseDouble(sc.nextLine());
                        account.deposit(amt);
                        System.out.println("Deposited. New balance: " + account.getBalance());
                        repo.save(account);
                    }
                    case "3" -> {
                        System.out.print("Amount to withdraw: ");
                        double amt = Double.parseDouble(sc.nextLine());
                        account.withdraw(amt);
                        System.out.println("Withdrawn. New balance: " + account.getBalance());
                        repo.save(account);
                    }
                    case "4" -> {
                        System.out.println("Transactions:");
                        for (TransactionRecord tr : account.getTransactions()) {
                            System.out.println(tr);
                        }
                    }
                    case "5" -> {
                        repo.save(account);
                        System.out.println("Logged out.");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    // Admin
    public void printAllAccounts() {
        Collection<BankAccount> all = repo.findAll();
        if (all.isEmpty()) System.out.println("No accounts.");
        else all.forEach(System.out::println);
    }
}
