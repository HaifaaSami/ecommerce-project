package service;

import model.Order;

/** FACADE pattern -> Subsystem class: notifies the customer. */
public class NotificationService {
    public void notifyCustomer(Order order, String message) {
        System.out.println("  [Notification] To customer of order #" + order.getId() + ": " + message);
    }
}
