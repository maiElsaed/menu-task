import java.util.ArrayList;
import java.util.List;

/**
 * Keeps the product catalog and all orders in memory.
 */
public class Store {
    private final List<Product> catalog;
    private final List<Order> orders;
    private int nextOrderNumber;

    public Store() {
        catalog = new ArrayList<>();
        orders = new ArrayList<>();
        nextOrderNumber = 1001;

        // The only place that decides which product is Regular, Bulk or Fragile.
        catalog.add(new RegularProduct("P1", "Wireless Mouse", 350.00));
        catalog.add(new BulkProduct("P2", "USB-C Cable", 120.00, 5, 10));
        catalog.add(new FragileProduct("P3", "Glass Vase", 480.00, 30.00));
        catalog.add(new BulkProduct("P4", "Notebook A5", 45.00, 10, 15));
        catalog.add(new RegularProduct("P5", "Desk Lamp", 900.00));
        catalog.add(new FragileProduct("P6", "Ceramic Mug Set", 260.00, 20.00));
    }

    public List<Product> getCatalog() {
        return List.copyOf(catalog);
    }

    public Product findProduct(String productId) {
        String wanted = productId == null ? "" : productId.trim();
        for (Product product : catalog) {
            if (product.getId().equalsIgnoreCase(wanted)) {
                return product;
            }
        }
        throw new IllegalArgumentException("Product not found: " + wanted);
    }

    public Order createOrder(String customerName) {
        // The constructor throws before anything is stored or the counter changes.
        Order order = new Order("ORD-" + nextOrderNumber, customerName);
        orders.add(order);
        nextOrderNumber++;
        return order;
    }

    public Order findOrder(String orderId) {
        String wanted = orderId == null ? "" : orderId.trim();
        for (Order order : orders) {
            if (order.getOrderId().equalsIgnoreCase(wanted)) {
                return order;
            }
        }
        throw new IllegalArgumentException("Order not found: " + wanted);
    }

    public List<Order> getAllOrders() {
        return List.copyOf(orders);
    }
}
