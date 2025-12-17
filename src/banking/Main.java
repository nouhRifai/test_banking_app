import banking.domain.Account;
import banking.exception.BankingException;

import java.util.Scanner;

void main() {
    Account account = new Account();
    Scanner sc = new Scanner(System.in);

    while (true) {
        System.out.println("\n1) deposit  2) withdraw  3) statement  4) balance  0) exit");
        System.out.print("> ");
        String choice = sc.nextLine().trim();

        try {
            switch (choice) {
                case "1" -> {
                    System.out.print("amount: ");
                    int amount = Integer.parseInt(sc.nextLine().trim());
                    account.deposit(amount);
                    System.out.println("✅ deposit ok");
                }
                case "2" -> {
                    System.out.print("amount: ");
                    int amount = Integer.parseInt(sc.nextLine().trim());
                    account.withdraw(amount);
                    System.out.println("✅ withdraw ok");
                }
                case "3" -> account.printStatement();
                case "4" -> System.out.println("Balance: " + account.getBalance());
                case "0" -> { System.out.println("bye"); return; }
                default -> System.out.println("Unknown option");
            }
        } catch (BankingException e) {
            // business error: keep app alive
            System.out.println("❌ Operation failed: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number");
        } catch (Exception e) {
            // unexpected error: still keep app alive (or log and exit if you prefer)
            System.out.println("⚠️ Unexpected error: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
