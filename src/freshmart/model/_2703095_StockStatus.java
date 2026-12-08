package freshmart.model;

public enum _2703095_StockStatus {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    // Assumption: 10 units or fewer is treated as Low Stock
    public static final int LOW_STOCK_THRESHOLD = 10;

    private final String displayName;

    _2703095_StockStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    // Only "In Stock" products can be ordered (business rule)
    public boolean isOrderable() {
        return this == IN_STOCK;
    }

    // status from a stock quantity
    public static _2703095_StockStatus fromQuantity(int quantity) {
        if (quantity <= 0) {
            return OUT_OF_STOCK;
        }
        if (quantity <= LOW_STOCK_THRESHOLD) {
            return LOW_STOCK;
        }
        return IN_STOCK;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
