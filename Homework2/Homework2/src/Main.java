import facade.CheckoutFacade;
import model.Order;
import model.Product;
import orders.BasicOrderService;
import orders.CachingOrderService;
import orders.LoggingOrderService;
import orders.OrderService;
import payment.CardPayment;
import payment.CashOnDelivery;
import payment.ExternalPayPalLib;
import payment.PayPalAdapter;
import payment.PaymentStrategy;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final List<Product> CATALOG = List.of(
            new Product("Laptop", 1200.00),
            new Product("Mouse", 25.00),
            new Product("Keyboard", 45.00)
    );

    private static final Scanner in = new Scanner(System.in);

    // DECORATOR: the original service wrapped with caching, then with logging
    private static final OrderService orderService =
            new LoggingOrderService(new CachingOrderService(new BasicOrderService()));

    // FACADE: Main only knows this object, not the inventory/shipping/notification services
    private static final CheckoutFacade checkout = new CheckoutFacade();

    // ADAPTER: the external library instance (shared by every PayPal payment)
    private static final ExternalPayPalLib payPalLib = new ExternalPayPalLib();

    private static Integer currentOrderId = null;

    // run with -Decho=true when feeding input from a file, so the output shows what was typed
    private static final boolean ECHO_INPUT = Boolean.getBoolean("echo");

    public static void main(String[] args) {
        System.out.println("=== Simple Order Management System ===");
        while (true) {
            printMenu();
            String choice = readLine("Choose: ");
            if (choice == null) return;   // end of input
            System.out.println();
            switch (choice) {
                case "1" -> createOrder();
                case "2" -> choosePaymentMethod();
                case "3" -> withOrder(checkout::placeOrder);   // one call to the facade
                case "4" -> withOrder(Order::ship);
                case "5" -> withOrder(Order::deliver);
                case "6" -> withOrder(Order::cancel);
                case "7" -> withOrder(o -> { System.out.println("  " + o); return true; });
                case "8" -> { System.out.println("Goodbye!"); return; }
                default  -> System.out.println("  Invalid choice.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("------------------------------------------");
        System.out.println("Current order: " + (currentOrderId == null ? "none" : "#" + currentOrderId));
        System.out.println("1) Create order");
        System.out.println("2) Choose payment method");
        System.out.println("3) Pay (checkout)");
        System.out.println("4) Ship");
        System.out.println("5) Deliver");
        System.out.println("6) Cancel");
        System.out.println("7) Show status");
        System.out.println("8) Exit");
    }

    private static void createOrder() {
        System.out.println("  Products:");
        for (int i = 0; i < CATALOG.size(); i++) {
            System.out.println("   " + (i + 1) + ") " + CATALOG.get(i));
        }
        int p = readInt("  Product number: ", 1, CATALOG.size());
        if (p < 0) return;
        int q = readInt("  Quantity: ", 1, 100);
        if (q < 0) return;
        Order order = orderService.createOrder(CATALOG.get(p - 1), q);
        currentOrderId = order.getId();
        System.out.println("  Created: " + order);
    }

    private static void choosePaymentMethod() {
        Order order = currentOrder();
        if (order == null) return;
        System.out.println("  1) Bank card   2) Cash on delivery   3) PayPal");
        String c = readLine("  Method: ");
        if (c == null) return;

        // Choosing WHICH strategy to create happens here (user input).
        // The code that EXECUTES the payment (PendingState.pay) has no if/switch on the type.
        PaymentStrategy strategy;
        switch (c) {
            case "1" -> strategy = new CardPayment(readLine("  Card number (16 digits): "));
            case "2" -> strategy = new CashOnDelivery();
            case "3" -> strategy = new PayPalAdapter(payPalLib, readLine("  PayPal email: "));
            default  -> { System.out.println("  Invalid method."); return; }
        }
        order.setPaymentStrategy(strategy);   // change the strategy at runtime
        System.out.println("  Payment method for order #" + order.getId() + " set to: " + strategy);
    }

    // ---------- helpers ----------

    private interface OrderAction { boolean apply(Order order); }

    private static void withOrder(OrderAction action) {
        Order order = currentOrder();
        if (order != null) action.apply(order);
    }

    private static Order currentOrder() {
        if (currentOrderId == null) {
            System.out.println("  [ERROR] No order yet. Create an order first (option 1).");
            return null;
        }
        return orderService.findOrder(currentOrderId);   // goes through the decorators
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) return null;
        String line = in.nextLine().trim();
        if (ECHO_INPUT) System.out.println(line);   // only when input comes from a file
        return line;
    }

    private static int readInt(String prompt, int min, int max) {
        String s = readLine(prompt);
        try {
            int v = Integer.parseInt(s);
            if (v >= min && v <= max) return v;
        } catch (Exception ignored) { }
        System.out.println("  Invalid number.");
        return -1;
    }
}
