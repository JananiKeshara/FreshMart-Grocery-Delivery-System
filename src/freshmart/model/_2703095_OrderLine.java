package freshmart.model;

import freshmart.util._2703095_MoneyUtil;

/**
 * One product line of an order. Product details and price are copied
 * so the invoice stays correct even if the product changes later.
 **/
public class _2703095_OrderLine {

    private final String productId;
    private final String productName;
    private final _2703095_Category category;
    private final double unitPrice;
    private final int quantity;

    // Used when the order is built from a selected product
    public _2703095_OrderLine(_2703095_Product product, int quantity) {
        this(product.getProductId(), product.getName(), product.getCategory(),
                product.getUnitPrice(), quantity);
    }

    // Used when loading saved orders from the CSV file
    public _2703095_OrderLine(String productId, String productName, _2703095_Category category,
                              double unitPrice, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public _2703095_Category getCategory() { return category; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }

    // Unit Price * Quantity
    public double getLineTotal() {
        return _2703095_MoneyUtil.round(unitPrice * quantity);
    }
}
