package state;

import model.Order;

/**
 * Default behaviour for every state: the operation is NOT allowed.
 * Each concrete state overrides only the operations that are allowed in it,
 * so a forbidden operation prints a clear error and the state does not change.
 */
public abstract class BaseOrderState implements OrderState {

    @Override public void pay(Order order)     { reject(order, "pay"); }
    @Override public void ship(Order order)    { reject(order, "ship"); }
    @Override public void deliver(Order order) { reject(order, "deliver"); }
    @Override public void cancel(Order order)  { reject(order, "cancel"); }

    protected void reject(Order order, String operation) {
        System.out.println("  [ERROR] Cannot " + operation + " order #" + order.getId()
                + " because it is " + getName() + ". " + hint());
    }

    /** Extra explanation shown with the error message. */
    protected abstract String hint();
}
