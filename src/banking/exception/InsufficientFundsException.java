package banking.exception;

public class InsufficientFundsException extends BankingException {
    public InsufficientFundsException(int balance, int amount) {
        super("Insufficient funds. Balance=" + balance + ", amount=" + amount);
    }
}
