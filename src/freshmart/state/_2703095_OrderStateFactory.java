package freshmart.state;

/** Rebuilds a state object from its saved name. **/
public final class _2703095_OrderStateFactory {

    private _2703095_OrderStateFactory() {
    }

    public static _2703095_OrderState fromName(String name) {
        switch (name) {
            case "Placed": return new _2703095_PlacedState();
            case "Processing": return new _2703095_ProcessingState();
            case "Out for Delivery": return new _2703095_OutForDeliveryState();
            case "Delivered": return new _2703095_DeliveredState();
            case "Cancelled": return new _2703095_CancelledState();
            default: throw new IllegalArgumentException("Unknown order status: " + name);
        }
    }
}
