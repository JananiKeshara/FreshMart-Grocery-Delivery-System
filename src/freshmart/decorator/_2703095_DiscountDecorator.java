package freshmart.decorator;

import freshmart.model._2703095_Category;
import freshmart.util._2703095_BusinessRules;
import freshmart.util._2703095_MoneyUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Bill step 2: category specific discount when the order value exceeds LKR 10,000. **/
public class _2703095_DiscountDecorator extends _2703095_BillDecorator {

    public _2703095_DiscountDecorator(_2703095_BillComponent wrapped, _2703095_BillContext context) {
        super(wrapped, context);
    }

    @Override
    protected List<_2703095_BillItem> createItems() {
        List<_2703095_BillItem> items = new ArrayList<>();
        if (!context.isDiscountEligible()) {
            items.add(new _2703095_BillItem("Discount (order value not above LKR "
                    + _2703095_MoneyUtil.format(_2703095_BusinessRules.DISCOUNT_THRESHOLD) + ")", 0.0));
            return items;
        }
        for (Map.Entry<_2703095_Category, Double> entry : context.getCategorySubtotals().entrySet()) {
            _2703095_Category category = entry.getKey();
            double rate = context.strategyFor(category).getDiscountRate();
            items.add(new _2703095_BillItem(
                    String.format("Discount - %s (%.0f%%)", category, rate * 100),
                    -context.discountFor(category)));
        }
        return items;
    }
}
