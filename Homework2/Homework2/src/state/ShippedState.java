package state;

import model.Order;

/** Shipped: allowed -> deliver only (an order on the way cannot be cancelled). */
public class ShippedState extends BaseOrderState {

    @Override
    public void deliver(Order order) {
        System.out.println("  Order #" + order.getId() + " delivered to the customer.");
        order.setState(new DeliveredState());
    }

    @Override public String getName() { return "Shipped"; }
    @Override protected String hint() { return "The order is on its way; it can only be delivered."; }
}
