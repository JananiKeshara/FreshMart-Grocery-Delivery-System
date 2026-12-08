package freshmart.strategy;

import freshmart.model._2703095_Category;

/** Concrete strategy: Fruits pricing rules from Table 1. **/
public class _2703095_FruitsPricingStrategy extends _2703095_AbstractPricingStrategy {

    public _2703095_FruitsPricingStrategy() {
        super(_2703095_Category.FRUITS, 350.0, 2500.0, 0.05, 0.05);
    }
}
