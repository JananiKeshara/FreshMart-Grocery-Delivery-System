package freshmart.strategy;

import freshmart.model._2703095_Category;

/** Concrete strategy: Dairy pricing rules from Table 1. 
**/
public class _2703095_DairyPricingStrategy extends _2703095_AbstractPricingStrategy {

    public _2703095_DairyPricingStrategy() {
        super(_2703095_Category.DAIRY, 400.0, 3000.0, 0.08, 0.08);
    }
}
