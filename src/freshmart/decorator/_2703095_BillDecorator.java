package freshmart.decorator;

import freshmart.util._2703095_MoneyUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for every bill layer.
 **/
public abstract class _2703095_BillDecorator implements _2703095_BillComponent {

    protected final _2703095_BillComponent wrapped;
    protected final _2703095_BillContext context;

    protected _2703095_BillDecorator(_2703095_BillComponent wrapped, _2703095_BillContext context) {
        this.wrapped = wrapped;
        this.context = context;
    }

    // Each layer says what it adds (negative for a discount)
    protected abstract List<_2703095_BillItem> createItems();

    @Override
    public double getAmount() {
        double total = wrapped.getAmount();
        for (_2703095_BillItem item : createItems()) {
            total += item.getAmount();
        }
        return _2703095_MoneyUtil.round(total);
    }

    @Override
    public List<_2703095_BillItem> getBreakdown() {
        List<_2703095_BillItem> items = new ArrayList<>(wrapped.getBreakdown());
        items.addAll(createItems());
        return items;
    }
}
