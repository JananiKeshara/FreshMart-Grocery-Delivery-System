package freshmart.decorator;

/** bill breakdown, e.g. "Delivery fee" = 300.00. Discounts are negative. **/
public class _2703095_BillItem {

    private final String label;
    private final double amount;

    public _2703095_BillItem(String label, double amount) {
        this.label = label;
        this.amount = amount;
    }

    public String getLabel() { return label; }
    public double getAmount() { return amount; }
}
