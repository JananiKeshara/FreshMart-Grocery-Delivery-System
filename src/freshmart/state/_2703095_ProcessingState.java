package freshmart.state;

import freshmart.model._2703095_Order;

/**
 * Order is being prepared (intermediate status).
 * Can move to Out for Delivery or be cancelled.
 **/
public class _2703095_ProcessingState implements _2703095_OrderState {

    @Override
    public String getName() { return "Processing"; }

    @Override
    public void next(_2703095_Order order) {
        order.changeState(new _2703095_OutForDeliveryState());
    }

    @Override
    public void cancel(_2703095_Order order) {
        order.changeState(new _2703095_CancelledState());
    }

    @Override
    public boolean canCancel() { return true; }
}
