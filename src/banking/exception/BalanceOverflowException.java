package banking.exception;

public class BalanceOverflowException extends BankingException {
    public BalanceOverflowException(int balance, int amount) {
        super("Balance overflow. Balance=" + balance + ", amount=" + amount);
    }
}
