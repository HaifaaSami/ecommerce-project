package state;

import model.Order;

/** STATE pattern -> State interface: the operations whose behaviour depends on the order's state. */
public interface OrderState {
    void pay(Order order);
    void ship(Order order);
    void deliver(Order order);
    void cancel(Order order);
    String getName();
}
