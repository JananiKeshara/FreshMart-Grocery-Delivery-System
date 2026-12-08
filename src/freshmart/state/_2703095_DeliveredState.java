package freshmart.state;

import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Order;

/** Final state: the order has been delivered. **/
public class _2703095_DeliveredState implements _2703095_OrderState {

    @Override
    public String getName() { return "Delivered"; }

    @Override
    public void next(_2703095_Order order) throws _2703095_ValidationException {
        throw new _2703095_ValidationException(
                "Order " + order.getOrderId() + " has already been delivered.");
    }

    @Override
    public void cancel(_2703095_Order order) throws _2703095_ValidationException {
        throw new _2703095_ValidationException(
                "Order " + order.getOrderId() + " cannot be cancelled because it has been delivered.");
    }

    @Override
    public boolean canCancel() { return false; }
}
