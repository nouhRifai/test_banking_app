package banking.domain;

public class TransactionTest {

    static void main() {
        testSuccessfulDepositHasExpectedFields();
        testSuccessfulWithdrawSignedAmountIsNegative();
        testInvalidAmountThrows();
        testFailedTxHasFailedStatus();

        System.out.println("✅ TransactionTest passed");
    }

    static void testSuccessfulDepositHasExpectedFields() {
        Transaction tx = Transaction.successfulDeposit(100);

        assertTrue(tx.getId() != null, "id should not be null");
        assertTrue(tx.getCreatedAt() != null, "createdAt should not be null");

        assertEquals(100, tx.getAmount(), "amount");
        assertEquals(TransactionType.DEPOSIT, tx.getType(), "type");
        assertTrue(tx.isSuccess(), "status should be success");
        assertEquals(100, tx.signedAmount(), "signed amount for deposit");
    }

    static void testSuccessfulWithdrawSignedAmountIsNegative() {
        Transaction tx = Transaction.successfulWithdraw(40);

        assertEquals(TransactionType.WITHDRAW, tx.getType(), "type");
        assertTrue(tx.isSuccess(), "status should be success");
        assertEquals(-40, tx.signedAmount(), "signed amount for withdraw");
    }

    static void testInvalidAmountThrows() {
        try {
            Transaction.successfulDeposit(0);
            fail("Expected exception for amount=0");
        } catch (RuntimeException ignored) {}

        try {
            Transaction.successfulWithdraw(-5);
            fail("Expected exception for amount<0");
        } catch (RuntimeException ignored) {}
    }

    static void testFailedTxHasFailedStatus() {
        Transaction tx = Transaction.failedDeposit(10);
        assertTrue(tx.isFailed(), "failedDeposit should produce FAILED status");
    }

    // ---- tiny assertions ----
    static void assertEquals(Object expected, Object actual, String msg) {
        if ((expected == null && actual != null) || (expected != null && !expected.equals(actual))) {
            throw new AssertionError(msg + " | expected=" + expected + " actual=" + actual);
        }
    }

    static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    static void fail(String msg) {
        throw new AssertionError(msg);
    }
}
