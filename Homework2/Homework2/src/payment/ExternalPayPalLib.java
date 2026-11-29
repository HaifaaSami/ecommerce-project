package payment;

/**
 * ADAPTER pattern -> Adaptee.
 * Simulates an EXTERNAL PayPal library. Its interface is different from PaymentStrategy
 * and we are NOT allowed to modify it.
 */
public class ExternalPayPalLib {
    private int nextTransaction = 1001;

    /** @return a transaction id, or null if the transaction was rejected. */
    public String makeTransaction(double value, String currency) {
        if (value <= 0) {
            System.out.println("  [PayPal SDK] Rejected: invalid value.");
            return null;
        }
        String txId = "PP-TX-" + (nextTransaction++);
        System.out.println("  [PayPal SDK] Transaction " + txId + " completed: "
                + String.format("%.2f", value) + " " + currency);
        return txId;
    }
}
