package orders;

import model.Order;
import model.Product;

/** DECORATOR pattern -> Component interface. */
public interface OrderService {
    Order createOrder(Product product, int quantity);
    Order findOrder(int id);
}
