package freshmart.state;

import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Order;

/**
 * STATE PATTERN.
 * Each state decides which transitions are allowed or not.
 **/
public interface _2703095_OrderState {

    String getName();

    // Move the order to the next stage of its lifecycle
    void next(_2703095_Order order) throws _2703095_ValidationException;

    // Cancel the order (only allowed before Out for Delivery)
    void cancel(_2703095_Order order) throws _2703095_ValidationException;

    boolean canCancel();
}
