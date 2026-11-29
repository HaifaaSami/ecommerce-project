package payment;

/**
 * ADAPTER pattern -> Adapter.
 * Implements the interface our system expects (PaymentStrategy) and translates
 * pay(amount) into the external library's makeTransaction(value, currency).
 * The rest of the system sees it as just another payment strategy.
 */
public class PayPalAdapter implements PaymentStrategy {
    private static final String CURRENCY = "USD";

    private final ExternalPayPalLib payPal;   // the adaptee
    private final String email;

    public PayPalAdapter(ExternalPayPalLib payPal, String email) {
        this.payPal = payPal;
        this.email = email;
    }

    @Override
    public boolean pay(double amount) {
        System.out.println("  [PayPalAdapter] Converting pay(" + String.format("%.2f", amount)
                + ") -> makeTransaction(value, \"" + CURRENCY + "\") for " + email);
        String transactionId = payPal.makeTransaction(amount, CURRENCY);
        return transactionId != null;   // adapt the result to boolean
    }

    @Override
    public String toString() {
        return "PayPal (" + email + ")";
    }
}
