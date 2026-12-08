package freshmart.strategy;

import freshmart.model._2703095_Category;
import java.util.EnumMap;
import java.util.Map;

/**
 * Keeps one pricing strategy per category.
 **/
public class _2703095_PricingStrategyRegistry {

    private final Map<_2703095_Category, _2703095_PricingStrategy> strategies =
            new EnumMap<>(_2703095_Category.class);

    public _2703095_PricingStrategyRegistry() {
        register(new _2703095_VegetablesPricingStrategy());
        register(new _2703095_FruitsPricingStrategy());
        register(new _2703095_DairyPricingStrategy());
        register(new _2703095_HouseholdEssentialsPricingStrategy());
    }

    public final void register(_2703095_PricingStrategy strategy) {
        strategies.put(strategy.getCategory(), strategy);
    }

    public boolean isRegistered(_2703095_Category category) {
        return strategies.containsKey(category);
    }

    public _2703095_PricingStrategy getStrategy(_2703095_Category category) {
        _2703095_PricingStrategy strategy = strategies.get(category);
        if (strategy == null) {
            throw new IllegalStateException("No pricing strategy registered for " + category);
        }
        return strategy;
    }
}
