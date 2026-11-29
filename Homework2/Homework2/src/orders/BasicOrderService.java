package orders;

import model.Order;
import model.Product;

import java.util.HashMap;
import java.util.Map;

/**
 * DECORATOR pattern -> Concrete component (the ORIGINAL class).
 * Stores orders in memory. It is NOT modified to add logging or caching.
 */
public class BasicOrderService implements OrderService {
    private final Map<Integer, Order> storage = new HashMap<>();
    private int nextId = 1;

    @Override
    public Order createOrder(Product product, int quantity) {
        Order order = new Order(nextId++, product, quantity);
        storage.put(order.getId(), order);
        return order;
    }

    @Override
    public Order findOrder(int id) {
        System.out.println("  [Storage] Loading order #" + id + " from storage (slow operation)...");
        return storage.get(id);
    }
}
