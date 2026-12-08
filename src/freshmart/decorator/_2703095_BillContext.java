package freshmart.decorator;

import freshmart.model._2703095_Category;
import freshmart.strategy._2703095_PricingStrategy;
import freshmart.strategy._2703095_PricingStrategyRegistry;
import freshmart.util._2703095_BusinessRules;
import freshmart.util._2703095_MoneyUtil;
import java.util.EnumMap;
import java.util.Map;

/**
 * Holds the things every bill layer needs (category subtotals and the pricing
  strategies). 
 **/
public class _2703095_BillContext {

    private final Map<_2703095_Category, Double> categorySubtotals;
    private final _2703095_PricingStrategyRegistry registry;
    private final double productTotal;

    public _2703095_BillContext(Map<_2703095_Category, Double> categorySubtotals,
                                _2703095_PricingStrategyRegistry registry) {
        this.categorySubtotals = new EnumMap<>(_2703095_Category.class);
        this.categorySubtotals.putAll(categorySubtotals);
        this.registry = registry;
        double total = 0;
        for (double value : categorySubtotals.values()) {
            total += value;
        }
        this.productTotal = _2703095_MoneyUtil.round(total);
    }

    public Map<_2703095_Category, Double> getCategorySubtotals() { return categorySubtotals; }

    public double getProductTotal() { return productTotal; }

    public _2703095_PricingStrategy strategyFor(_2703095_Category category) {
        return registry.getStrategy(category);
    }

    // Order value must EXCEED LKR 10,000 to get a discount
    public boolean isDiscountEligible() {
        return productTotal > _2703095_BusinessRules.DISCOUNT_THRESHOLD;
    }

    public double discountFor(_2703095_Category category) {
        if (!isDiscountEligible()) {
            return 0.0;
        }
        return strategyFor(category).calculateDiscount(categorySubtotals.get(category));
    }

    // Product value after discount (the amount tax is calculated on)
    public double taxableAmountFor(_2703095_Category category) {
        return _2703095_MoneyUtil.round(categorySubtotals.get(category) - discountFor(category));
    }

    // Assumption: one delivery per order, charged at the highest category fee
    public _2703095_Category getDeliveryFeeCategory() {
        _2703095_Category highest = null;
        for (_2703095_Category category : categorySubtotals.keySet()) {
            if (highest == null
                    || strategyFor(category).getDeliveryFee() > strategyFor(highest).getDeliveryFee()) {
                highest = category;
            }
        }
        return highest;
    }

    public double getDeliveryFee() {
        _2703095_Category category = getDeliveryFeeCategory();
        return category == null ? 0.0 : strategyFor(category).getDeliveryFee();
    }
}
