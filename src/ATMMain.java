import java.util.*;

public class ATMMain {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("🏧 Welcome to ATM Simulator");
        System.out.println("1. Create Account");
        System.out.println("2. Login");
        int ch = sc.nextInt();

        if (ch == 1) {
            sc.nextLine();
            System.out.print("Name: ");
            String name = sc.nextLine();
            System.out.print("Card Number: ");
            String card = sc.nextLine();
            System.out.print("PIN: ");
            int pin = sc.nextInt();

            AccountDAO.createAccount(name, card, pin);
        }

        System.out.print("\nEnter Card Number: ");
        String card = sc.next();
        System.out.print("Enter PIN: ");
        int pin = sc.nextInt();

        int accId = AccountDAO.login(card, pin);

        if (accId == -1) {
            System.out.println("❌ Invalid Login");
            return;
        }

        while (true) {
            System.out.println("\n1.Balance  2.Deposit  3.Withdraw  4.Statement  5.Delete Account  6.Exit");

            int c = sc.nextInt();

            switch (c) {
                case 1 -> AccountDAO.checkBalance(accId);

                case 2 -> {
                    System.out.print("Amount: ");
                    TransactionDAO.deposit(accId, sc.nextDouble());
                }

                case 3 -> {
                    System.out.print("Amount: ");
                    TransactionDAO.withdraw(accId, sc.nextDouble());
                }

                case 4 -> TransactionDAO.miniStatement(accId);

                case 5 -> {
                    AccountDAO dao = new AccountDAO();
                    if (dao.deleteAccount(card)) {
                        System.out.println("✅ Account deleted successfully");
                        return;
                    } else {
                        System.out.println("❌ Unable to delete account");
                    }
                }

                case 6 -> {
                    System.out.println("👋 Goodbye");
                    return;
                }

                default -> System.out.println("⚠️ Invalid option");
            }
        }
    }
}
