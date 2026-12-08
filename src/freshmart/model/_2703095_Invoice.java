package freshmart.model;

import freshmart.decorator._2703095_BillComponent;
import freshmart.decorator._2703095_BillItem;
import freshmart.util._2703095_MoneyUtil;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * A detailed invoice: customer details, product lines, product total,
 * discounts, delivery fee, tax and the final payable amount.
 **/
public class _2703095_Invoice {

    private static final int WIDTH = 80;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String invoiceNumber;
    private final _2703095_Order order;
    private final _2703095_BillComponent bill;
    private final LocalDateTime generatedAt;

    public _2703095_Invoice(String invoiceNumber, _2703095_Order order, _2703095_BillComponent bill) {
        this.invoiceNumber = invoiceNumber;
        this.order = order;
        this.bill = bill;
        this.generatedAt = LocalDateTime.now();
    }

    public String getInvoiceNumber() { return invoiceNumber; }
    public _2703095_Order getOrder() { return order; }
    public double getFinalAmount() { return bill.getAmount(); }

    public String format() {
        _2703095_Customer c = order.getCustomer();
        StringBuilder sb = new StringBuilder();
        sb.append(line('=')).append('\n');
        sb.append(center("FRESHMART GROCERY DELIVERY")).append('\n');
        sb.append(center("INVOICE")).append('\n');
        sb.append(line('=')).append('\n');
        sb.append(String.format("Invoice No : %-20s Date   : %s%n", invoiceNumber, generatedAt.format(TIME_FORMAT)));
        sb.append(String.format("Order No   : %-20s Status : %s%n", order.getOrderId(), order.getStatusName()));
        sb.append(line('-')).append('\n');
        sb.append("CUSTOMER DETAILS\n");
        sb.append("  NIC       : ").append(c.getNic()).append('\n');
        sb.append("  Name      : ").append(c.getFullName()).append('\n');
        sb.append("  Contact   : ").append(c.getContactNumber()).append('\n');
        sb.append("  Email     : ").append(c.getEmail()).append('\n');
        sb.append("  Address   : ").append(c.getDeliveryAddress()).append('\n');
        sb.append("  Delivery  : ").append(order.getDeliveryDate()).append(", ")
                .append(order.getTimeSlot()).append('\n');
        sb.append(line('-')).append('\n');
        sb.append(String.format("%-9s %-21s %-20s %10s %4s %11s%n",
                "ID", "Product", "Category", "Unit Price", "Qty", "Line Total"));
        sb.append(line('-')).append('\n');
        for (_2703095_OrderLine l : order.getLines()) {
            sb.append(String.format("%-9s %-21s %-20s %10s %4d %11s%n",
                    l.getProductId(), cut(l.getProductName(), 21), cut(l.getCategory().toString(), 20),
                    _2703095_MoneyUtil.format(l.getUnitPrice()), l.getQuantity(),
                    _2703095_MoneyUtil.format(l.getLineTotal())));
        }
        sb.append(line('-')).append('\n');
        for (_2703095_BillItem item : bill.getBreakdown()) {
            String amount = (item.getAmount() < 0 ? "-" : "") + _2703095_MoneyUtil.format(Math.abs(item.getAmount()));
            sb.append(String.format("%-64s LKR %11s%n", item.getLabel(), amount));
        }
        sb.append(line('=')).append('\n');
        sb.append(String.format("%-64s LKR %11s%n", "FINAL PAYABLE AMOUNT",
                _2703095_MoneyUtil.format(bill.getAmount())));
        sb.append(line('=')).append('\n');
        sb.append(center("Thank you for shopping with FreshMart!")).append('\n');
        return sb.toString();
    }

    private static String line(char ch) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < WIDTH; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }

    private static String center(String text) {
        int pad = Math.max(0, (WIDTH - text.length()) / 2);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pad; i++) {
            sb.append(' ');
        }
        return sb.append(text).toString();
    }

    private static String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + ".";
    }
}
