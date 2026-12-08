package freshmart.strategy;

import freshmart.model._2703095_Category;

/** Concrete strategy: Household Essentials pricing rules from Table 1
**/
public class _2703095_HouseholdEssentialsPricingStrategy extends _2703095_AbstractPricingStrategy {

    public _2703095_HouseholdEssentialsPricingStrategy() {
        super(_2703095_Category.HOUSEHOLD_ESSENTIALS, 500.0, 4000.0, 0.10, 0.10);
    }
}
