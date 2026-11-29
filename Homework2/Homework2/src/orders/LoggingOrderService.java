package orders;

import model.Order;
import model.Product;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** DECORATOR pattern -> Concrete decorator: adds logging before/after each call. */
public class LoggingOrderService extends OrderServiceDecorator {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    public LoggingOrderService(OrderService wrapped) {
        super(wrapped);
    }

    @Override
    public Order createOrder(Product product, int quantity) {
        log("createOrder(" + product.getName() + ", " + quantity + ") called");
        Order order = super.createOrder(product, quantity);
        log("createOrder -> created order #" + order.getId());
        return order;
    }

    @Override
    public Order findOrder(int id) {
        log("findOrder(" + id + ") called");
        Order order = super.findOrder(id);
        log("findOrder -> " + (order == null ? "not found" : "found, status " + order.getStatusName()));
        return order;
    }

    private void log(String message) {
        System.out.println("  [LOG " + LocalTime.now().format(TIME) + "] " + message);
    }
}
