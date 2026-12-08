package freshmart.strategy;

import freshmart.model._2703095_Category;

/**
 * Shared implementation for the concrete pricing strategies.
 **/
public abstract class _2703095_AbstractPricingStrategy implements _2703095_PricingStrategy {

    private final _2703095_Category category;
    private final double deliveryFee;
    private final double minimumOrderValue;
    private final double discountRate;
    private final double taxRate;

    protected _2703095_AbstractPricingStrategy(_2703095_Category category, double deliveryFee,
                                               double minimumOrderValue, double discountRate,
                                               double taxRate) {
        this.category = category;
        this.deliveryFee = deliveryFee;
        this.minimumOrderValue = minimumOrderValue;
        this.discountRate = discountRate;
        this.taxRate = taxRate;
    }

    @Override
    public _2703095_Category getCategory() { return category; }

    @Override
    public double getDeliveryFee() { return deliveryFee; }

    @Override
    public double getMinimumOrderValue() { return minimumOrderValue; }

    @Override
    public double getDiscountRate() { return discountRate; }

    @Override
    public double getTaxRate() { return taxRate; }
}