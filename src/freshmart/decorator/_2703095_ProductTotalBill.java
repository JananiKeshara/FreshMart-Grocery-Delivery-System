package freshmart.decorator;

import java.util.ArrayList;
import java.util.List;

/** The base bill (step 1): the product total = sum of (Unit Price * Quantity). **/
public class _2703095_ProductTotalBill implements _2703095_BillComponent {

    private final _2703095_BillContext context;

    public _2703095_ProductTotalBill(_2703095_BillContext context) {
        this.context = context;
    }

    @Override
    public double getAmount() {
        return context.getProductTotal();
    }

    @Override
    public List<_2703095_BillItem> getBreakdown() {
        List<_2703095_BillItem> items = new ArrayList<>();
        items.add(new _2703095_BillItem("Product total", context.getProductTotal()));
        return items;
    }
}
