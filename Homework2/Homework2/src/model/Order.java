package model;

import payment.PaymentStrategy;
import state.OrderState;
import state.PendingState;

/**
 * STATE pattern  -> Context: keeps the current state and delegates every operation to it.
 * STRATEGY pattern -> Context: keeps the selected payment strategy and lets it be changed at runtime.
 */
public class Order {
    private final int id;
    private final Product product;
    private final int quantity;

    private OrderState state = new PendingState();   // every new order starts as Pending
    private PaymentStrategy paymentStrategy;          // chosen by the customer (can be changed)

    public Order(int id, Product product, int quantity) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
    }

    // ---------- operations: delegated to the current state ----------
    // Each method returns true if the state actually changed (operation succeeded).

    public boolean pay()     { return run(() -> state.pay(this)); }
    public boolean ship()    { return run(() -> state.ship(this)); }
    public boolean deliver() { return run(() -> state.deliver(this)); }
    public boolean cancel()  { return run(() -> state.cancel(this)); }

    private boolean run(Runnable operation) {
        OrderState before = state;
        operation.run();
        return state != before;
    }

    // ---------- used by the state classes ----------

    public void setState(OrderState newState) {
        System.out.println("  [STATE] Order #" + id + ": " + state.getName() + " -> " + newState.getName());
        this.state = newState;
    }

    // ---------- Strategy ----------

    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    public PaymentStrategy getPaymentStrategy() { return paymentStrategy; }

    // ---------- getters ----------

    public int getId()             { return id; }
    public Product getProduct()    { return product; }
    public int getQuantity()       { return quantity; }
    public double getAmount()      { return product.getPrice() * quantity; }
    public String getStatusName()  { return state.getName(); }

    @Override
    public String toString() {
        return "Order #" + id + " | " + quantity + " x " + product.getName()
                + " | Total: $" + String.format("%.2f", getAmount())
                + " | Payment: " + (paymentStrategy == null ? "not selected" : paymentStrategy)
                + " | Status: " + state.getName();
    }
}
