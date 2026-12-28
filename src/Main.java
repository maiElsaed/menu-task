import java.util.List;
import java.util.Scanner;

/**
 * Console menu for the ShopEase Order Manager.
 * This is the only class that talks to the user. It contains no business rules.
 */
public class Main {
    private static final String LINE = "----------------------------------------------";

    private static Scanner scanner;
    private static Store store;
    /** When run with -Decho=true, typed input is echoed (useful when input is piped from a file). */
    private static final boolean ECHO = Boolean.getBoolean("echo");

    public static void main(String[] args) {
        scanner = new Scanner(System.in);
        store = new Store();

        printMenu();
        boolean running = true;
        while (running) {
            String input = prompt("\nChoose an option: ");
            if (input == null) { // end of input stream
                System.out.println("Goodbye!");
                break;
            }
            try {
                int choice = parseInt(input);
                running = handleChoice(choice);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (EndOfInputException e) {
                System.out.println();
                System.out.println("Goodbye!");
                running = false;
            }
        }
    }

    private static boolean handleChoice(int choice) {
        switch (choice) {
            case 1: viewProducts(); break;
            case 2: createOrder(); break;
            case 3: addProduct(); break;
            case 4: removeProduct(); break;
            case 5: viewOrderDetails(); break;
            case 6: payForOrder(); break;
            case 7: shipOrder(); break;
            case 8: deliverOrder(); break;
            case 9: cancelOrder(); break;
            case 10: viewAllOrders(); break;
            case 0:
                System.out.println("Goodbye!");
                return false;
            default:
                System.out.println("Error: Invalid option. Please choose a number from the menu.");
        }
        return true;
    }

    private static void printMenu() {
        System.out.println("===== ShopEase Order Manager =====");
        System.out.println("1. View products");
        System.out.println("2. Create new order");
        System.out.println("3. Add product to order");
        System.out.println("4. Remove product from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Mark order as delivered");
        System.out.println("9. Cancel order");
        System.out.println("10. View all orders");
        System.out.println("0. Exit");
    }

    // ---------------- menu options ----------------

    private static void viewProducts() {
        System.out.println();
        System.out.println("--- Product Catalog ---");
        System.out.printf("%-4s %-18s %8s   %s%n", "ID", "Name", "Price", "Pricing");
        for (Product p : store.getCatalog()) {
            System.out.printf("%-4s %-18s %8s   %s%n",
                    p.getId(), p.getName(), money(p.getBasePrice()), p.getPricingNote());
        }
    }

    private static void createOrder() {
        String name = readLine("Customer name: ");
        Order order = store.createOrder(name);
        System.out.println("Order " + order.getOrderId() + " created for " + order.getCustomerName()
                + ". Status: " + order.getStatus());
    }

    private static void addProduct() {
        Order order = readOrder();
        Product product = store.findProduct(readLine("Product ID: "));
        int quantity = parseInt(readLine("Quantity: "));
        OrderItem item = order.addItem(product, quantity);
        System.out.println("Added " + quantity + " x " + product.getName() + " to " + order.getOrderId()
                + ". Now: quantity " + item.getQuantity() + ", line total " + money(item.getTotal()));
    }

    private static void removeProduct() {
        Order order = readOrder();
        String productId = readLine("Product ID: ").trim();
        order.removeItem(productId);
        System.out.println("Removed " + productId.toUpperCase() + " from " + order.getOrderId()
                + ". New total: " + money(order.calculateTotal()));
    }

    private static void viewOrderDetails() {
        Order order = readOrder();
        System.out.println(LINE);
        System.out.printf("Order: %-15s Customer: %s%n", order.getOrderId(), order.getCustomerName());
        System.out.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");
        System.out.println(LINE);

        List<OrderItem> items = order.getItems();
        if (items.isEmpty()) {
            System.out.println("(no items yet)");
        } else {
            System.out.printf("%-3s %-18s %4s %12s%n", "#", "Product", "Qty", "Line Total");
            int lineNumber = 1;
            for (OrderItem item : items) {
                System.out.printf("%-3d %-18s %4d %12s%n", lineNumber++,
                        item.getProduct().getName(), item.getQuantity(), money(item.getTotal()));
            }
        }
        System.out.println(LINE);
        System.out.println("Order Total: " + money(order.calculateTotal()));

        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.println("Fee: " + money(order.getPaymentFee())
                    + " | Amount charged: " + money(order.getAmountPaid()));
        }
    }

    private static void payForOrder() {
        Order order = readOrder();
        System.out.println("Order total: " + money(order.calculateTotal()));
        System.out.println("Payment method: 1. Cash on Delivery  2. Card  3. Wallet");
        int methodChoice = parseInt(readLine("Choose method: "));

        // Object creation only: after this, the code works through the PaymentMethod reference.
        PaymentMethod method;
        switch (methodChoice) {
            case 1:
                method = new CashOnDelivery();
                break;
            case 2: {
                String holder = readLine("Card holder name: ");
                String number = readLine("Card number: ");
                double limit = parseDouble(readLine("Available limit: "));
                method = new CardPayment(holder, number, limit);
                break;
            }
            case 3: {
                String phone = readLine("Phone number: ");
                double balance = parseDouble(readLine("Balance: "));
                method = new WalletPayment(phone, balance);
                break;
            }
            default:
                throw new IllegalArgumentException("Invalid payment method. Please choose 1, 2 or 3.");
        }

        if (order.pay(method)) {
            System.out.println("Payment successful with " + order.getPaymentMethodName() + ".");
            System.out.println("Order total: " + money(order.calculateTotal())
                    + " | Fee: " + money(order.getPaymentFee())
                    + " | Amount charged: " + money(order.getAmountPaid()));
            System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        } else {
            System.out.println("Payment declined by " + method.getName() + ". Order "
                    + order.getOrderId() + " is still " + order.getStatus() + ".");
        }
    }

    private static void shipOrder() {
        Order order = readOrder();
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    private static void deliverOrder() {
        Order order = readOrder();
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    private static void cancelOrder() {
        Order order = readOrder();
        double refund = order.cancel();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        if (refund > 0) {
            System.out.println("Refund: " + money(refund) + " (the payment fee of "
                    + money(order.getPaymentFee()) + " is not refunded)");
        } else {
            System.out.println("No payment was taken, so no refund is needed.");
        }
    }

    private static void viewAllOrders() {
        List<Order> orders = store.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        System.out.println("--- All Orders ---");
        System.out.printf("%-10s %-18s %5s %10s   %s%n", "Order ID", "Customer", "Lines", "Total", "Status");
        for (Order o : orders) {
            System.out.printf("%-10s %-18s %5d %10s   %s%n", o.getOrderId(), o.getCustomerName(),
                    o.getItems().size(), money(o.calculateTotal()), o.getStatus());
        }
    }

    // ---------------- input helpers ----------------

    private static Order readOrder() {
        return store.findOrder(readLine("Order ID: "));
    }

    /** Prints a prompt and reads a full line; returns null at end of input. */
    private static String prompt(String text) {
        System.out.print(text);
        if (!scanner.hasNextLine()) {
            return null;
        }
        String line = scanner.nextLine();
        if (ECHO) {
            System.out.println(line);
        }
        return line;
    }

    private static String readLine(String text) {
        String line = prompt(text);
        if (line == null) {
            throw new EndOfInputException();
        }
        return line;
    }

    private static int parseInt(String text) {
        return Integer.parseInt(text.trim());
    }

    private static double parseDouble(String text) {
        double value = Double.parseDouble(text.trim());
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new NumberFormatException("Not a finite number");
        }
        return value;
    }

    private static String money(double amount) {
        return String.format("%.2f", amount);
    }

    /** Signals that the input stream ended in the middle of a question. */
    private static class EndOfInputException extends RuntimeException {
    }
}
