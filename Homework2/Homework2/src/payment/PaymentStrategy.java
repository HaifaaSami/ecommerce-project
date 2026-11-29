package payment;

/** STRATEGY pattern -> Strategy interface. Returns true if the payment succeeded. */
public interface PaymentStrategy {
    boolean pay(double amount);
}
