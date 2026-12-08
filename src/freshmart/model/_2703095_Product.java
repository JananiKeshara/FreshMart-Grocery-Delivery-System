package freshmart.model;

import freshmart.exception._2703095_ValidationException;
import freshmart.util._2703095_Validator;

public class _2703095_Product {

    private final String productId;          // unique, cannot change
    private String name;
    private _2703095_Category category;
    private double unitPrice;
    private int stockQuantity;
    private _2703095_StockStatus stockStatus;

    public _2703095_Product(String productId, String name, _2703095_Category category,
                            double unitPrice, int stockQuantity)
            throws _2703095_ValidationException {
        this.productId = _2703095_Validator.requireValidProductId(productId);
        this.name = _2703095_Validator.requireNonBlank(name, "Product name");
        this.category = _2703095_Validator.requireNonNull(category, "Category");
        this.unitPrice = _2703095_Validator.requirePositive(unitPrice, "Unit price");
        this.stockQuantity = _2703095_Validator.requireNonNegative(stockQuantity, "Stock quantity");
        this.stockStatus = _2703095_StockStatus.fromQuantity(this.stockQuantity);
    }

    // ---------- Getters ----------
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public _2703095_Category getCategory() { return category; }
    public double getUnitPrice() { return unitPrice; }
    public int getStockQuantity() { return stockQuantity; }
    public _2703095_StockStatus getStockStatus() { return stockStatus; }

    // ---------- Validated setters (administrator) ----------
    public void setName(String name) throws _2703095_ValidationException {
        this.name = _2703095_Validator.requireNonBlank(name, "Product name");
    }

    public void setCategory(_2703095_Category category) throws _2703095_ValidationException {
        this.category = _2703095_Validator.requireNonNull(category, "Category");
    }

    public void setUnitPrice(double unitPrice) throws _2703095_ValidationException {
        this.unitPrice = _2703095_Validator.requirePositive(unitPrice, "Unit price");
    }

    // refreshes the stock status automatically
    public void setStockQuantity(int stockQuantity) throws _2703095_ValidationException {
        this.stockQuantity = _2703095_Validator.requireNonNegative(stockQuantity, "Stock quantity");
        this.stockStatus = _2703095_StockStatus.fromQuantity(this.stockQuantity);
    }

    // administrator set the status directly
    public void setStockStatus(_2703095_StockStatus stockStatus) throws _2703095_ValidationException {
        this.stockStatus = _2703095_Validator.requireNonNull(stockStatus, "Stock status");
    }

    // ---------- Behaviour ----------
    public boolean isOrderable() {
        return stockStatus.isOrderable();
    }

    public boolean hasEnoughStock(int quantity) {
        return quantity > 0 && quantity <= stockQuantity;
    }

    public void reduceStock(int quantity) throws _2703095_ValidationException {
        if (!hasEnoughStock(quantity)) {
            throw new _2703095_ValidationException(
                    "Insufficient stock for " + name + " (available: " + stockQuantity + ").");
        }
        setStockQuantity(stockQuantity - quantity);
    }

    public void increaseStock(int quantity) throws _2703095_ValidationException {
        _2703095_Validator.requirePositive(quantity, "Quantity");
        setStockQuantity(stockQuantity + quantity);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | LKR %.2f | Qty: %d | %s",
                productId, name, category, unitPrice, stockQuantity, stockStatus);
    }
}
