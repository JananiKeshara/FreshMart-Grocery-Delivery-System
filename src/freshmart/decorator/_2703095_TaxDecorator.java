package freshmart.decorator;

import freshmart.model._2703095_Category;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Bill step 4: adds tax according to each product category (on the discounted product value). **/
public class _2703095_TaxDecorator extends _2703095_BillDecorator {

    public _2703095_TaxDecorator(_2703095_BillComponent wrapped, _2703095_BillContext context) {
        super(wrapped, context);
    }

    @Override
    protected List<_2703095_BillItem> createItems() {
        List<_2703095_BillItem> items = new ArrayList<>();
        for (Map.Entry<_2703095_Category, Double> entry : context.getCategorySubtotals().entrySet()) {
            _2703095_Category category = entry.getKey();
            double rate = context.strategyFor(category).getTaxRate();
            double tax = context.strategyFor(category).calculateTax(context.taxableAmountFor(category));
            items.add(new _2703095_BillItem(
                    String.format("Tax - %s (%.0f%%)", category, rate * 100), tax));
        }
        return items;
    }
}
