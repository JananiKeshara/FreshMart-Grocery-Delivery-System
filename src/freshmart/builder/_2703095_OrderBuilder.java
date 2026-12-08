package freshmart.builder;

import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Category;
import freshmart.model._2703095_Customer;
import freshmart.model._2703095_Order;
import freshmart.model._2703095_OrderLine;
import freshmart.model._2703095_Product;
import freshmart.model._2703095_TimeSlot;
import freshmart.state._2703095_OrderState;
import freshmart.state._2703095_PlacedState;
import freshmart.strategy._2703095_PricingStrategy;
import freshmart.strategy._2703095_PricingStrategyRegistry;
import freshmart.util._2703095_MoneyUtil;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * BUILDER PATTERN - creates a complex delivery order step by step.
 **/
public class _2703095_OrderBuilder {

    private final _2703095_PricingStrategyRegistry registry;
    private final LocalDate today;

    private String orderId;
    private _2703095_Customer customer;
    private final Map<String, _2703095_Product> selectedProducts = new LinkedHashMap<>();
    private final Map<String, Integer> quantities = new LinkedHashMap<>();
    private LocalDate deliveryDate;
    private _2703095_TimeSlot timeSlot;
    private _2703095_OrderState initialState = new _2703095_PlacedState();

    public _2703095_OrderBuilder(_2703095_PricingStrategyRegistry registry) {
        this(registry, LocalDate.now());
    }

    // same-day rule can be tested here
    public _2703095_OrderBuilder(_2703095_PricingStrategyRegistry registry, LocalDate today) {
        this.registry = registry;
        this.today = today;
    }

    // ---------- Step 1: order ID ----------
    public _2703095_OrderBuilder orderId(String orderId) throws _2703095_ValidationException {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new _2703095_ValidationException("Order ID cannot be empty.");
        }
        this.orderId = orderId.trim();
        return this;
    }

    // ---------- Step 2: customer ----------
    public _2703095_OrderBuilder customer(_2703095_Customer customer) throws _2703095_ValidationException {
        if (customer == null) {
            throw new _2703095_ValidationException("A customer must be selected for the order.");
        }
        this.customer = customer;
        return this;
    }

    // ---------- Step 3: products and quantities ----------
    public _2703095_OrderBuilder addProduct(_2703095_Product product, int quantity)
            throws _2703095_ValidationException {
        if (product == null) {
            throw new _2703095_ValidationException("Product not found.");
        }
        if (quantity < 1) {
            throw new _2703095_ValidationException("Quantity must be at least 1.");
        }
        int totalQuantity = quantity;
        if (quantities.containsKey(product.getProductId())) {
            totalQuantity += quantities.get(product.getProductId());
        }
        validateProduct(product, totalQuantity);
        selectedProducts.put(product.getProductId(), product);
        quantities.put(product.getProductId(), totalQuantity);
        return this;
    }

    // ---------- Step 4: delivery date (same-day delivery is not allowed) ----------
    public _2703095_OrderBuilder deliveryDate(LocalDate date) throws _2703095_ValidationException {
        if (date == null) {
            throw new _2703095_ValidationException("Delivery date must be selected.");
        }
        if (date.isBefore(today)) {
            throw new _2703095_ValidationException("Delivery date cannot be in the past.");
        }
        if (date.equals(today)) {
            throw new _2703095_ValidationException("Same-day delivery is not allowed. Choose tomorrow or later.");
        }
        this.deliveryDate = date;
        return this;
    }

    // ---------- Step 5: delivery time slot ----------
    public _2703095_OrderBuilder timeSlot(_2703095_TimeSlot timeSlot) throws _2703095_ValidationException {
        if (timeSlot == null) {
            throw new _2703095_ValidationException("Delivery time slot must be selected.");
        }
        this.timeSlot = timeSlot;
        return this;
    }

    // ---------- Step 6: initial status ----------
    public _2703095_OrderBuilder initialState(_2703095_OrderState state) throws _2703095_ValidationException {
        if (!(state instanceof _2703095_PlacedState)) {
            throw new _2703095_ValidationException("A new order must start in the Placed status.");
        }
        this.initialState = state;
        return this;
    }

    // ---------- Final step: create the order ----------
    public _2703095_Order build() throws _2703095_ValidationException {
        if (customer == null) {
            throw new _2703095_ValidationException("A customer must be selected for the order.");
        }
        if (quantities.isEmpty()) {
            throw new _2703095_ValidationException("An order must contain at least one product.");
        }
        if (deliveryDate == null) {
            throw new _2703095_ValidationException("Delivery date must be selected.");
        }
        if (timeSlot == null) {
            throw new _2703095_ValidationException("Delivery time slot must be selected.");
        }
        if (orderId == null) {
            throw new _2703095_ValidationException("Order ID has not been assigned.");
        }

        // Stock may have changed since the product was added, so check again
        List<_2703095_OrderLine> lines = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            _2703095_Product product = selectedProducts.get(entry.getKey());
            validateProduct(product, entry.getValue());
            lines.add(new _2703095_OrderLine(product, entry.getValue()));
        }

        validateMinimumOrderValue(lines);

        return new _2703095_Order(orderId, customer, lines, deliveryDate, timeSlot,
                initialState, LocalDateTime.now());
    }

    // ---------- Validation helpers ----------
    private void validateProduct(_2703095_Product product, int quantity)
            throws _2703095_ValidationException {
        if (!registry.isRegistered(product.getCategory())) {
            throw new _2703095_ValidationException(
                    "No pricing rules are defined for category " + product.getCategory() + ".");
        }
        // Business rule: ALL selected products must be In Stock
        if (!product.isOrderable()) {
            throw new _2703095_ValidationException(
                    product.getName() + " is " + product.getStockStatus() + " and cannot be ordered.");
        }
        if (!product.hasEnoughStock(quantity)) {
            throw new _2703095_ValidationException(
                    "Only " + product.getStockQuantity() + " units of " + product.getName() + " are available.");
        }
    }

    // Assumption: the product total must reach the highest minimum order value
    // through the categories in the order
    private void validateMinimumOrderValue(List<_2703095_OrderLine> lines)
            throws _2703095_ValidationException {
        Map<_2703095_Category, Double> subtotals = new EnumMap<>(_2703095_Category.class);
        double productTotal = 0;
        for (_2703095_OrderLine line : lines) {
            double current = subtotals.containsKey(line.getCategory()) ? subtotals.get(line.getCategory()) : 0;
            subtotals.put(line.getCategory(), current + line.getLineTotal());
            productTotal += line.getLineTotal();
        }
        double required = 0;
        _2703095_Category requiredBy = null;
        for (_2703095_Category category : subtotals.keySet()) {
            _2703095_PricingStrategy strategy = registry.getStrategy(category);
            if (strategy.getMinimumOrderValue() > required) {
                required = strategy.getMinimumOrderValue();
                requiredBy = category;
            }
        }
        productTotal = _2703095_MoneyUtil.round(productTotal);
        if (productTotal < required) {
            throw new _2703095_ValidationException("Order value LKR " + _2703095_MoneyUtil.format(productTotal)
                    + " is below the minimum order value of LKR " + _2703095_MoneyUtil.format(required)
                    + " (" + requiredBy + ").");
        }
    }
}
