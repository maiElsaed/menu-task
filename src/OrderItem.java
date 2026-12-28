/**
 * One line inside an order: a product and how many units of it.
 */
public class OrderItem {
    public static final int MIN_QUANTITY = 1;
    public static final int MAX_QUANTITY = 50;

    private final Product product;
    private int quantity;

    public OrderItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        validateQuantity(quantity);
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotal() {
        return product.calculateItemTotal(quantity);
    }

    public void increaseQuantity(int extra) {
        if (extra < 1) {
            throw new IllegalArgumentException("Extra quantity must be at least 1.");
        }
        int newQuantity = quantity + extra;
        if (newQuantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Total quantity for " + product.getName()
                    + " cannot exceed " + MAX_QUANTITY + " (currently " + quantity + ").");
        }
        quantity = newQuantity;
    }

    private static void validateQuantity(int quantity) {
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between "
                    + MIN_QUANTITY + " and " + MAX_QUANTITY + ".");
        }
    }
}
