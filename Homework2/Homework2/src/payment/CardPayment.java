package payment;

/** STRATEGY pattern -> Concrete strategy: pay by bank card (charged now). */
public class CardPayment implements PaymentStrategy {
    private final String cardNumber;

    public CardPayment(String cardNumber) {
        this.cardNumber = cardNumber.replaceAll("\\s", "");
    }

    @Override
    public boolean pay(double amount) {
        if (!cardNumber.matches("\\d{16}")) {
            System.out.println("  [Card] Invalid card number (must be 16 digits). Payment declined.");
            return false;
        }
        System.out.println("  [Card] Charged $" + String.format("%.2f", amount)
                + " to card ****" + cardNumber.substring(12) + ". Paid now.");
        return true;
    }

    @Override
    public String toString() {
        return "Bank Card";
    }
}
