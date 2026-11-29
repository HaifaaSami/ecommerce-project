package state;

import model.Order;

/** Paid: allowed -> ship, cancel (with refund). */
public class PaidState extends BaseOrderState {

    @Override
    public void ship(Order order) {
        System.out.println("  Order #" + order.getId() + " handed to the courier.");
        order.setState(new ShippedState());
    }

    @Override
    public void cancel(Order order) {
        System.out.println("  Order #" + order.getId() + " cancelled. Refund of $"
                + String.format("%.2f", order.getAmount()) + " issued via " + order.getPaymentStrategy() + ".");
        order.setState(new CancelledState());
    }

    @Override public String getName() { return "Paid"; }
    @Override protected String hint() { return "The order is already paid; it can be shipped or cancelled."; }
}
