package freshmart.ui;

import freshmart.model._2703095_Category;
import freshmart.model._2703095_Customer;
import freshmart.model._2703095_Order;
import freshmart.model._2703095_Product;
import freshmart.service._2703095_InvoiceService;
import freshmart.util._2703095_MoneyUtil;
import java.util.List;
import java.util.Map;

/** Prints headings, messages and tables so every screen looks the same**/
public final class _2703095_ConsoleFormatter {

    private static final int WIDTH = 86;

    private _2703095_ConsoleFormatter() {
    }

    private static String line(char ch) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < WIDTH; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }

    public static void header(String title) {
        System.out.println();
        System.out.println(line('='));
        System.out.println("  " + title);
        System.out.println(line('='));
    }

    public static void success(String message) {
        System.out.println("[OK] " + message);
    }

    public static void error(String message) {
        System.out.println("[ERROR] " + message);
    }

    public static void info(String message) {
        System.out.println("[INFO] " + message);
    }

    // ---------- Products ----------
    public static void printProducts(List<_2703095_Product> products) {
        if (products.isEmpty()) {
            System.out.println("  (no products found)");
            return;
        }
        System.out.println(line('-'));
        System.out.println(String.format("%-9s %-22s %-21s %11s %5s  %s",
                "ID", "Name", "Category", "Price (LKR)", "Qty", "Status"));
        System.out.println(line('-'));
        for (_2703095_Product p : products) {
            System.out.println(String.format("%-9s %-22s %-21s %11s %5d  %s",
                    p.getProductId(), cut(p.getName(), 22), p.getCategory(),
                    _2703095_MoneyUtil.format(p.getUnitPrice()), p.getStockQuantity(), p.getStockStatus()));
        }
        System.out.println(line('-'));
    }

    public static void printInventoryByCategory(Map<_2703095_Category, List<_2703095_Product>> inventory) {
        for (Map.Entry<_2703095_Category, List<_2703095_Product>> entry : inventory.entrySet()) {
            System.out.println();
            System.out.println(">> " + entry.getKey().toString().toUpperCase());
            printProducts(entry.getValue());
        }
    }

    // ---------- Customers ----------
    public static void printCustomers(List<_2703095_Customer> customers) {
        if (customers.isEmpty()) {
            System.out.println("  (no customers registered)");
            return;
        }
        System.out.println(line('-'));
        System.out.println(String.format("%-14s %-22s %-14s %s", "NIC", "Name", "Contact", "Email"));
        System.out.println(line('-'));
        for (_2703095_Customer c : customers) {
            System.out.println(String.format("%-14s %-22s %-14s %s",
                    c.getNic(), cut(c.getFullName(), 22), c.getContactNumber(), c.getEmail()));
        }
        System.out.println(line('-'));
    }

    public static void printCustomerDetails(_2703095_Customer c) {
        System.out.println("  NIC      : " + c.getNic());
        System.out.println("  Name     : " + c.getFullName());
        System.out.println("  Contact  : " + c.getContactNumber());
        System.out.println("  Email    : " + c.getEmail());
        System.out.println("  Address  : " + c.getDeliveryAddress());
    }

    // ---------- Orders ----------
    public static void printOrders(List<_2703095_Order> orders, _2703095_InvoiceService invoices,
                                   boolean showCustomer) {
        if (orders.isEmpty()) {
            System.out.println("  (no orders found)");
            return;
        }
        System.out.println(line('-'));
        System.out.println(String.format("%-9s %-14s %-11s %-19s %5s %-16s %12s",
                "Order", showCustomer ? "Customer NIC" : "", "Delivery", "Time slot", "Items", "Status", "Total (LKR)"));
        System.out.println(line('-'));
        for (_2703095_Order o : orders) {
            System.out.println(String.format("%-9s %-14s %-11s %-19s %5d %-16s %12s",
                    o.getOrderId(), showCustomer ? o.getCustomer().getNic() : "", o.getDeliveryDate(),
                    o.getTimeSlot(), o.getLines().size(), o.getStatusName(),
                    _2703095_MoneyUtil.format(invoices.getFinalAmount(o))));
        }
        System.out.println(line('-'));
    }

    private static String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + ".";
    }
}
