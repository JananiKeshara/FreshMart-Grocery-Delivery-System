package freshmart.state;

import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Order;

/** Final state: the order was cancelled. **/
public class _2703095_CancelledState implements _2703095_OrderState {

    @Override
    public String getName() { return "Cancelled"; }

    @Override
    public void next(_2703095_Order order) throws _2703095_ValidationException {
        throw new _2703095_ValidationException(
                "Order " + order.getOrderId() + " is cancelled and cannot move to another status.");
    }

    @Override
    public void cancel(_2703095_Order order) throws _2703095_ValidationException {
        throw new _2703095_ValidationException(
                "Order " + order.getOrderId() + " is already cancelled.");
    }

    @Override
    public boolean canCancel() { return false; }
}
