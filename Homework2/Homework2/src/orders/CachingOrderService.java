package orders;

import model.Order;

import java.util.HashMap;
import java.util.Map;

/** DECORATOR pattern -> Concrete decorator: caches findOrder results to avoid slow lookups. */
public class CachingOrderService extends OrderServiceDecorator {
    private final Map<Integer, Order> cache = new HashMap<>();

    public CachingOrderService(OrderService wrapped) {
        super(wrapped);
    }

    @Override
    public Order findOrder(int id) {
        if (cache.containsKey(id)) {
            System.out.println("  [CACHE] Hit for order #" + id);
            return cache.get(id);
        }
        System.out.println("  [CACHE] Miss for order #" + id);
        Order order = super.findOrder(id);
        if (order != null) {
            cache.put(id, order);
        }
        return order;
    }
}
