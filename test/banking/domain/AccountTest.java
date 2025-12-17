package banking.domain;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

public class AccountTest {

    static void main() throws Exception {
        testDepositIncreasesBalanceAndAddsSuccessTx();
        testWithdrawDecreasesBalanceAndAddsSuccessTx();
        testWithdrawInsufficientFundsRecordsFailedTx();
        testDepositOverflowRecordsFailedTx();
        testNegativeDepositRecordsFailedTx();
        testNegativeWithdrawRecordsFailedTx();
        testPrintStatementNewestFirstBalanceIsCoherent();
        testMutualExclusionWithConcurrentDeposits();

        System.out.println("✅ All tests passed");
    }

    // ---------- Tests ----------

    static void testDepositIncreasesBalanceAndAddsSuccessTx() {
        Account a = new Account();

        a.deposit(100);

        assertEquals(100, a.getBalance(), "balance after deposit");
        Transaction last = lastTx(a);
        assertTrue(last.isSuccess(), "deposit should record success tx");
        assertEquals(TransactionType.DEPOSIT, last.getType(), "tx type");
        assertEquals(100, last.getAmount(), "tx amount");
    }

    static void testWithdrawDecreasesBalanceAndAddsSuccessTx() {
        Account a = new Account();
        a.deposit(200);

        a.withdraw(70);

        assertEquals(130, a.getBalance(), "balance after withdraw");
        Transaction last = lastTx(a);
        assertTrue(last.isSuccess(), "withdraw should record success tx");
        assertEquals(TransactionType.WITHDRAW, last.getType(), "tx type");
        assertEquals(70, last.getAmount(), "tx amount");
    }

    static void testWithdrawInsufficientFundsRecordsFailedTx() {
        Account a = new Account();

        try {
            a.withdraw(50);
            fail("Expected exception for insufficient funds (or return early if you chose no-throw)");
        } catch (RuntimeException ignored) {

        }

        assertEquals(0, a.getBalance(), "balance unchanged on failed withdraw");
        Transaction last = lastTx(a);
        assertTrue(last.isFailed(), "failed withdraw should be recorded");
        assertEquals(TransactionType.WITHDRAW, last.getType(), "tx type");
        assertEquals(50, last.getAmount(), "tx amount");
    }

    static void testDepositOverflowRecordsFailedTx() {
        Account a = new Account();
        a.deposit(Integer.MAX_VALUE);

        try {
            a.deposit(1);
            fail("Expected overflow exception (or return early if no-throw)");
        } catch (RuntimeException ignored) {}

        assertEquals(Integer.MAX_VALUE, a.getBalance(), "balance unchanged on overflow");
        Transaction last = lastTx(a);
        assertTrue(last.isFailed(), "failed deposit overflow should be recorded");
        assertEquals(TransactionType.DEPOSIT, last.getType(), "tx type");
        assertEquals(1, last.getAmount(), "tx amount");
    }

    static void testNegativeDepositRecordsFailedTx() {
        Account a = new Account();

        try {
            a.deposit(-10);
            fail("Expected invalid amount exception (or return early if no-throw)");
        } catch (RuntimeException ignored) {}

        assertEquals(0, a.getBalance(), "balance unchanged on invalid deposit");

        Transaction last = lastTx(a);
        assertTrue(last.isFailed(), "failed invalid deposit should be recorded");
        assertEquals(TransactionType.DEPOSIT, last.getType(), "tx type");
        assertEquals(-10, last.getAmount(), "tx amount");
    }

    static void testNegativeWithdrawRecordsFailedTx() {
        Account a = new Account();
        a.deposit(20);

        try {
            a.withdraw(-5);
            fail("Expected invalid amount exception (or return early if no-throw)");
        } catch (RuntimeException ignored) {}

        assertEquals(20, a.getBalance(), "balance unchanged on invalid withdraw");
        Transaction last = lastTx(a);
        assertTrue(last.isFailed(), "failed invalid withdraw should be recorded");
        assertEquals(TransactionType.WITHDRAW, last.getType(), "tx type");
        assertEquals(-5, last.getAmount(), "tx amount");
    }

    static void testPrintStatementNewestFirstBalanceIsCoherent() {
        Account a = new Account();
        a.deposit(100);    // balance 100
        a.withdraw(40);    // balance 60
        a.deposit(10);     // balance 70

        String out = captureStdout(a::printStatement);

        // Basic sanity checks
        assertTrue(out.contains("Date"), "statement header printed");

        String[] lines = out.split("\\R");

        // find first data line (skip header)
        String firstData = null;
        for (String line : lines) {
            if (line.startsWith("Date")) continue;
            if (line.trim().isEmpty()) continue;
            firstData = line;
            break;
        }
        assertTrue(firstData != null, "statement should have at least 1 transaction line");
        assertTrue(firstData.trim().endsWith("70"), "newest line should show current balance 70");
    }

    static void testMutualExclusionWithConcurrentDeposits() throws Exception {
        Account a = new Account();

        int threads = 20;
        int perThreadDeposits = 5_000;
        int amount = 1;

        Thread[] ts = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            ts[i] = new Thread(() -> {
                for (int j = 0; j < perThreadDeposits; j++) {
                    a.deposit(amount);
                }
            });
        }

        for (Thread t : ts) t.start();
        for (Thread t : ts) t.join();

        int expected = threads * perThreadDeposits * amount;
        assertEquals(expected, a.getBalance(), "balance after concurrent deposits");
    }

    // ---------- Helpers ----------

    static Transaction lastTx(Account a) {
        List<Transaction> txs = a.getTransactions();
        assertTrue(!txs.isEmpty(), "expected at least one transaction recorded");
        return txs.getLast();
    }

    static String captureStdout(Runnable action) {
        PrintStream old = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));
        try {
            action.run();
            return baos.toString();
        } finally {
            System.setOut(old);
        }
    }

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
