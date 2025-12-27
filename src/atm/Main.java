package atm;

import atm.exceptions.*;

import java.util.Scanner;

public class Main {
    // Team info
    static final String TEAM = "DualCore Developers";
    static final String MEMBER1 = "Md. Enjamul Islam";
    static final String MEMBER2 = "Miss Yeasmin Akter";

    public static void main(String[] args) {
        System.out.println("ATM Management System - " + TEAM);
        System.out.println("Team Members: " + MEMBER1 + " , " + MEMBER2);
        AccountManager manager = new AccountManager();
        manager.load(); // load persisted data if exists

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Register account");
            System.out.println("2. Login");
            System.out.println("3. Admin: List accounts");
            System.out.println("4. Save & Exit");
            System.out.print("Choice: ");
            String choice = sc.nextLine();

            try {
                switch (choice) {
                    case "1" -> manager.registerInteractive(sc);
                    case "2" -> manager.loginInteractive(sc);
                    case "3" -> {
                        System.out.print("Enter admin password: ");
                        String pw = sc.nextLine();
                        if ("admin123".equals(pw)) manager.printAllAccounts();
                        else System.out.println("Invalid admin password.");
                    }
                    case "4" -> {
                        manager.save();
                        System.out.println("Saved. Exiting.");
                        sc.close();
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
