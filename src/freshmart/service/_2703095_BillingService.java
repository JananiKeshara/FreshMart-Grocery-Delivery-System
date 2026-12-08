package freshmart.service;

import freshmart.decorator._2703095_BillComponent;
import freshmart.decorator._2703095_BillContext;
import freshmart.decorator._2703095_DeliveryFeeDecorator;
import freshmart.decorator._2703095_DiscountDecorator;
import freshmart.decorator._2703095_ProductTotalBill;
import freshmart.decorator._2703095_TaxDecorator;
import freshmart.model._2703095_Order;
import freshmart.strategy._2703095_PricingStrategyRegistry;

/**
 * Builds the final bill in layers (DECORATOR pattern), as per the order given in
 * the brief: product total -> discount -> delivery fee -> tax.
 **/
public class _2703095_BillingService {

    private final _2703095_PricingStrategyRegistry registry;

    public _2703095_BillingService(_2703095_PricingStrategyRegistry registry) {
        this.registry = registry;
    }

    public _2703095_BillComponent calculateBill(_2703095_Order order) {
        _2703095_BillContext context = new _2703095_BillContext(order.getCategorySubtotals(), registry);

        _2703095_BillComponent bill = new _2703095_ProductTotalBill(context);   // step 1
        bill = new _2703095_DiscountDecorator(bill, context);                   // step 2
        bill = new _2703095_DeliveryFeeDecorator(bill, context);                // step 3
        bill = new _2703095_TaxDecorator(bill, context);                        // step 4
        return bill;                                                            // step 5: getAmount()
    }
}
