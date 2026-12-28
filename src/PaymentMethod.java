/**
 * What every payment method must be able to do.
 */
public interface PaymentMethod {

    String getName();

    double calculateFee(double orderTotal);

    boolean pay(double amount);
}
