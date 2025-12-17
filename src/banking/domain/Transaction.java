package banking.domain;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class Transaction {

    private final UUID id;
    private final int amount;
    private final TransactionType type;
    private final TransactionStatus status;
    private final Instant createdAt;

    private Transaction(int amount, TransactionType type, TransactionStatus status) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.amount = amount;
        this.type = type;
        this.status = status;
    }

    // -------- Static factory methods --------

    public static Transaction successfulDeposit(int amount) {

        return new Transaction(amount, TransactionType.DEPOSIT, TransactionStatus.SUCCESS);
    }

    public static Transaction failedDeposit(int amount) {

        return new Transaction(amount, TransactionType.DEPOSIT, TransactionStatus.FAILED);
    }

    public static Transaction successfulWithdraw(int amount) {

        return new Transaction(amount, TransactionType.WITHDRAW, TransactionStatus.SUCCESS);
    }

    public static Transaction failedWithdraw(int amount) {

        return new Transaction(amount, TransactionType.WITHDRAW, TransactionStatus.FAILED);
    }

    // -------- Getters --------

    public UUID getId() { return id; }
    public int getAmount() { return amount; }
    public TransactionType getType() { return type; }
    public Instant getCreatedAt() { return createdAt; }
    public String getCreatedAtDate() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        .withZone(ZoneId.systemDefault());

        return formatter.format(createdAt);
    }
    public String printTransaction() {
        return this.getCreatedAtDate() + "\t|| " + this.signedAmount() + "\t\t|| ";
    }

    // -------- Helpers --------

    public boolean isSuccess() {
        return status == TransactionStatus.SUCCESS;
    }

    public boolean isFailed() {
        return status == TransactionStatus.FAILED;
    }

    public int signedAmount() {
        return type == TransactionType.DEPOSIT ? amount : -amount;
    }
}
