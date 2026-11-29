package facade;

import model.Order;
import service.InventoryService;
import service.NotificationService;
import service.ShippingService;

/**
 * FACADE pattern -> Facade.
 * One simple method, placeOrder(), that coordinates all the services:
 * check stock -> pay (with the selected PaymentStrategy) -> arrange shipping -> notify,
 * and updates the order state (Pending -> Paid) through the State pattern.
 * Main does not know any of these services.
 */
public class CheckoutFacade {
    private final InventoryService inventory = new InventoryService();
    private final ShippingService shipping = new ShippingService();
    private final NotificationService notification = new NotificationService();

    public boolean placeOrder(Order order) {
        System.out.println("  ---- Checkout started for order #" + order.getId() + " ----");

        // 1) inventory
        if (!inventory.isAvailable(order.getProduct(), order.getQuantity())) {
            notification.notifyCustomer(order, "Sorry, the product is out of stock. Order not paid.");
            return false;
        }

        // 2) payment: the order delegates to its state, which uses the selected PaymentStrategy
        if (!order.pay()) {
            notification.notifyCustomer(order, "Checkout failed. Please check your payment method.");
            return false;
        }
        inventory.reserve(order.getProduct(), order.getQuantity());

        // 3) shipping
        String tracking = shipping.arrangeShipment(order);

        // 4) notification
        notification.notifyCustomer(order, "Payment received via " + order.getPaymentStrategy()
                + ". Tracking number: " + tracking + ".");

        System.out.println("  ---- Checkout finished. Status: " + order.getStatusName() + " ----");
        return true;
    }
}
