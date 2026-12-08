package freshmart.state;

import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Order;

/** Order is on its way. It can no longer be cancelled. **/
public class _2703095_OutForDeliveryState implements _2703095_OrderState {

    @Override
    public String getName() { return "Out for Delivery"; }

    @Override
    public void next(_2703095_Order order) {
        order.changeState(new _2703095_DeliveredState());
    }

    @Override
    public void cancel(_2703095_Order order) throws _2703095_ValidationException {
        throw new _2703095_ValidationException(
                "Order " + order.getOrderId() + " cannot be cancelled because it is already Out for Delivery.");
    }

    @Override
    public boolean canCancel() { return false; }
}
