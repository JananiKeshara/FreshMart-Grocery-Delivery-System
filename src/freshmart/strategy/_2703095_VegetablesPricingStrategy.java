package freshmart.strategy;

import freshmart.model._2703095_Category;

/** Concrete strategy: Vegetables pricing rules from Table 1 **/
public class _2703095_VegetablesPricingStrategy extends _2703095_AbstractPricingStrategy {

    public _2703095_VegetablesPricingStrategy() {
        super(_2703095_Category.VEGETABLES, 300.0, 2000.0, 0.05, 0.05);
    }
}