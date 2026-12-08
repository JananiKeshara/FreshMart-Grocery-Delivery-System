package freshmart.decorator;

import java.util.ArrayList;
import java.util.List;

/** Bill step 3: adds the delivery fee. **/
public class _2703095_DeliveryFeeDecorator extends _2703095_BillDecorator {

    public _2703095_DeliveryFeeDecorator(_2703095_BillComponent wrapped, _2703095_BillContext context) {
        super(wrapped, context);
    }

    @Override
    protected List<_2703095_BillItem> createItems() {
        List<_2703095_BillItem> items = new ArrayList<>();
        items.add(new _2703095_BillItem(
                "Delivery fee (" + context.getDeliveryFeeCategory() + " rate)",
                context.getDeliveryFee()));
        return items;
    }
}
