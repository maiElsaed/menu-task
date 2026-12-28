import java.util.ArrayList;
import java.util.List;

/**
 * An order holds its items, calculates its total, accepts a payment and
 * moves through its statuses while enforcing every business rule.
 */
public class Order {
    private final String orderId;
    private final String customerName;
    private final List<OrderItem> items;
    private OrderStatus status;
    private String paymentMethodName;
    private double paymentFee;
    private double amountPaid;

    public Order(String orderId, String customerName) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be empty.");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.orderId = orderId.trim();
        this.customerName = customerName.trim();
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.paymentMethodName = "";
        this.paymentFee = 0;
        this.amountPaid = 0;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public double getPaymentFee() {
        return paymentFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderItem addItem(Product product, int quantity) {
        requirePending();
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity < OrderItem.MIN_QUANTITY || quantity > OrderItem.MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between "
                    + OrderItem.MIN_QUANTITY + " and " + OrderItem.MAX_QUANTITY + ".");
        }
        OrderItem existing = findItem(product.getId());
        if (existing != null) {
            existing.increaseQuantity(quantity); // validates the combined quantity
            return existing;
        }
        OrderItem item = new OrderItem(product, quantity);
        items.add(item);
        return item;
    }

    public void removeItem(String productId) {
        requirePending();
        OrderItem existing = findItem(productId);
        if (existing == null) {
            String shown = productId == null ? "" : productId.trim();
            throw new IllegalArgumentException("Product " + shown + " is not in order " + orderId + ".");
        }
        items.remove(existing);
    }

    public double calculateTotal() {
        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getTotal();
        }
        return total;
    }

    public boolean pay(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }
        checkTransition(OrderStatus.PAID);
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot pay for an empty order.");
        }
        double total = calculateTotal();
        double fee = method.calculateFee(total);
        double amount = total + fee;
        if (!method.pay(amount)) {
            return false;
        }
        paymentMethodName = method.getName();
        paymentFee = fee;
        amountPaid = amount;
        status = OrderStatus.PAID;
        return true;
    }

    public void ship() {
        moveTo(OrderStatus.SHIPPED);
    }

    public void deliver() {
        moveTo(OrderStatus.DELIVERED);
    }

    public double cancel() {
        boolean wasPaid = status == OrderStatus.PAID;
        moveTo(OrderStatus.CANCELLED);
        return wasPaid ? calculateTotal() : 0.0;
    }

    // ---------- private helpers ----------

    private void checkTransition(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Cannot move order " + orderId
                    + " from " + status + " to " + next + ".");
        }
    }

    private void moveTo(OrderStatus next) {
        checkTransition(next);
        status = next;
    }

    private void requirePending() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Items can only be changed while the order is PENDING. Current status: " + status);
        }
    }

    private OrderItem findItem(String productId) {
        if (productId == null) {
            return null;
        }
        String wanted = productId.trim();
        for (OrderItem item : items) {
            if (item.getProduct().getId().equalsIgnoreCase(wanted)) {
                return item;
            }
        }
        return null;
    }
}
