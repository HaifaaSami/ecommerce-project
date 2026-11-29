package state;

import model.Order;
import payment.PaymentStrategy;

/** Pending: allowed -> pay, cancel. */
public class PendingState extends BaseOrderState {

    @Override
    public void pay(Order order) {
        PaymentStrategy payment = order.getPaymentStrategy();
        if (payment == null) {
            System.out.println("  [ERROR] No payment method selected for order #" + order.getId()
                    + ". Choose a payment method first.");
            return;
        }
        // No if/else on the payment type: the selected strategy does the work.
        boolean success = payment.pay(order.getAmount());
        if (success) {
            order.setState(new PaidState());
        } else {
            System.out.println("  [ERROR] Payment failed. Order #" + order.getId() + " is still Pending.");
        }
    }

    @Override
    public void cancel(Order order) {
        System.out.println("  Order #" + order.getId() + " cancelled before payment.");
        order.setState(new CancelledState());
    }

    @Override public String getName() { return "Pending"; }
    @Override protected String hint() { return "The order must be paid first."; }
}
