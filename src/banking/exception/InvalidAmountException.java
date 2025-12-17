package banking.exception;

public class InvalidAmountException extends BankingException {
    public InvalidAmountException(int amount) {
        super("Invalid amount: " + amount);
    }
}
