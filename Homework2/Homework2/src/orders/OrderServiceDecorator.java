package orders;

import model.Order;
import model.Product;

/**
 * DECORATOR pattern -> Base decorator.
 * Implements OrderService AND holds another OrderService; by default it just forwards the calls.
 */
public abstract class OrderServiceDecorator implements OrderService {
    protected final OrderService wrapped;

    protected OrderServiceDecorator(OrderService wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public Order createOrder(Product product, int quantity) {
        return wrapped.createOrder(product, quantity);
    }

    @Override
    public Order findOrder(int id) {
        return wrapped.findOrder(id);
    }
}
