package service;

import model.Order;

/** FACADE pattern -> Subsystem class: arranges the shipment. */
public class ShippingService {
    private int nextTracking = 5001;

    public String arrangeShipment(Order order) {
        String tracking = "TRK-" + (nextTracking++);
        System.out.println("  [Shipping] Shipment arranged for order #" + order.getId()
                + ". Tracking number: " + tracking);
        return tracking;
    }
}
