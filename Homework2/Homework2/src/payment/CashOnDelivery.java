package payment;

/** STRATEGY pattern -> Concrete strategy: cash on delivery (a small fee, collected later). */
public class CashOnDelivery implements PaymentStrategy {
    private static final double FEE = 2.00;

    @Override
    public boolean pay(double amount) {
        System.out.println("  [COD] Payment confirmed. The courier will collect $"
                + String.format("%.2f", amount + FEE) + " in cash (includes $"
                + String.format("%.2f", FEE) + " COD fee).");
        return true;
    }

    @Override
    public String toString() {
        return "Cash on Delivery";
    }
}
