package freshmart.state;

import freshmart.model._2703095_Order;

/** Order has been placed. Can move to Processing or be cancelled. **/
public class _2703095_PlacedState implements _2703095_OrderState {

    @Override
    public String getName() { return "Placed"; }

    @Override
    public void next(_2703095_Order order) {
        order.changeState(new _2703095_ProcessingState());
    }

    @Override
    public void cancel(_2703095_Order order) {
        order.changeState(new _2703095_CancelledState());
    }

    @Override
    public boolean canCancel() { return true; }
}