package freshmart.strategy;

import freshmart.model._2703095_Category;
import freshmart.util._2703095_MoneyUtil;

/**
 * STRATEGY PATTERN - the common interface for all category pricing rules.
 * discount rate and tax rate (Table 1 of the coursework).
 **/
public interface _2703095_PricingStrategy {

    _2703095_Category getCategory();

    double getDeliveryFee();

    double getMinimumOrderValue();

    // Rates are fractions, e.g. 0.05 means 5%
    double getDiscountRate();

    double getTaxRate();

    default double calculateDiscount(double amount) {
        return _2703095_MoneyUtil.round(amount * getDiscountRate());
    }

    default double calculateTax(double amount) {
        return _2703095_MoneyUtil.round(amount * getTaxRate());
    }
}
