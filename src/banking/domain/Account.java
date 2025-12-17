package banking.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import banking.service.AccountService;
import banking.exception.*;

public class Account implements AccountService {

    private int balance;
    private final List<Transaction> transactions = new ArrayList<>();
    private final Object lock = new Object();

    public Account() {
        this.balance = 0;
    }

    @Override
    public void deposit(int amount) {
        synchronized (lock) {
            if (amount <= 0) {
                transactions.add(Transaction.failedDeposit(amount));
                throw new InvalidAmountException(amount);
            }
            if (balance > Integer.MAX_VALUE - amount) {
                Transaction transaction = Transaction.failedDeposit(amount);
                transactions.add(transaction);
                throw new BalanceOverflowException(balance, amount);
            }
            transactions.add(Transaction.successfulDeposit(amount));
            balance += amount;

        }
    }

    @Override
    public void withdraw(int amount) {
        synchronized (lock) {
            if (amount <= 0) {
                transactions.add(Transaction.failedWithdraw(amount));
                throw new InvalidAmountException(amount);
            }
            if (balance < amount) {
                Transaction transaction = Transaction.failedWithdraw(amount);
                transactions.add(transaction);
                throw new InsufficientFundsException(balance, amount);
            }

            Transaction transaction = Transaction.successfulWithdraw(amount);
            transactions.add(transaction);
            balance -= amount;
        }
    }

    @Override
    public void printStatement() {
        List<Transaction> snapshot;
        int runningBalance;

        synchronized (lock) {
            snapshot = new ArrayList<>(transactions);
            runningBalance = this.balance;
        }

        System.out.println("Date\t\t|| Amount\t|| Balance");

        snapshot.removeIf(tx -> !tx.isSuccess());

        snapshot.sort(
                Comparator.comparing(Transaction::getCreatedAt).reversed()
        );
        for (Transaction tx : snapshot) {
            System.out.println(
                    tx.printTransaction() + runningBalance
            );
            runningBalance -= tx.signedAmount();
        }
    }

    public int getBalance() {
        synchronized (lock) {
            return balance;
        }
    }

    public List<Transaction> getTransactions() {
        synchronized (lock) {
            return List.copyOf(transactions);
        }
    }



}
