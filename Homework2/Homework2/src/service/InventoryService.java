package service;

import model.Product;

import java.util.LinkedHashMap;
import java.util.Map;

/** FACADE pattern -> Subsystem class: stock management (in-memory). */
public class InventoryService {
    private final Map<String, Integer> stock = new LinkedHashMap<>();

    public InventoryService() {
        stock.put("Laptop", 3);
        stock.put("Mouse", 10);
        stock.put("Keyboard", 0);   // out of stock, to test the failure case
    }

    public boolean isAvailable(Product product, int quantity) {
        int available = stock.getOrDefault(product.getName(), 0);
        boolean ok = available >= quantity;
        System.out.println("  [Inventory] " + product.getName() + ": requested " + quantity
                + ", available " + available + (ok ? " -> OK" : " -> NOT ENOUGH STOCK"));
        return ok;
    }

    public void reserve(Product product, int quantity) {
        stock.merge(product.getName(), -quantity, Integer::sum);
        System.out.println("  [Inventory] Reserved " + quantity + " x " + product.getName()
                + ". Remaining: " + stock.get(product.getName()));
    }
}
