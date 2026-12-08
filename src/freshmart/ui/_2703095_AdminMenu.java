package freshmart.ui;

import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Category;
import freshmart.model._2703095_Order;
import freshmart.model._2703095_Product;
import freshmart.model._2703095_StockStatus;
import freshmart.util._2703095_Validator;
import java.util.List;

/** The administrator's menu: products, inventory, customers and orders. **/
public class _2703095_AdminMenu {

    private final _2703095_AppContext ctx;
    private final _2703095_InputReader in;

    public _2703095_AdminMenu(_2703095_AppContext ctx, _2703095_InputReader in) {
        this.ctx = ctx;
        this.in = in;
    }

    public void run() {
        boolean running = true;
        while (running) {
            _2703095_ConsoleFormatter.header("ADMINISTRATOR MENU");
            System.out.println("  1. Add a new product");
            System.out.println("  2. Update product details (name, category, price)");
            System.out.println("  3. Update stock quantity");
            System.out.println("  4. Update stock status");
            System.out.println("  5. Remove a product");
            System.out.println("  6. View inventory by category");
            System.out.println("  7. Search products");
            System.out.println("  8. View all customers");
            System.out.println("  9. View all orders");
            System.out.println(" 10. Update order status (move to next stage)");
            System.out.println(" 11. View an invoice");
            System.out.println(" 12. View order activity log");
            System.out.println("  0. Logout");
            int choice = in.readInt("Enter choice: ", 0, 12);
            try {
                switch (choice) {
                    case 1: addProduct(); break;
                    case 2: updateProduct(); break;
                    case 3: updateStockQuantity(); break;
                    case 4: updateStockStatus(); break;
                    case 5: removeProduct(); break;
                    case 6: viewInventory(); break;
                    case 7: searchProducts(); break;
                    case 8: viewCustomers(); break;
                    case 9: viewOrders(); break;
                    case 10: updateOrderStatus(); break;
                    case 11: viewInvoice(); break;
                    case 12: viewActivityLog(); break;
                    default: running = false;
                }
            } catch (_2703095_ValidationException e) {
                _2703095_ConsoleFormatter.error(e.getMessage());
            }
        }
    }

    private void addProduct() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("ADD A NEW PRODUCT");
        String id = in.readValidated("Product ID (e.g. VEG-010): ", _2703095_Validator::requireValidProductId);
        if (ctx.inventory.productExists(id)) {
            throw new _2703095_ValidationException("A product with ID " + id + " already exists.");
        }
        String name = in.readValidated("Product name: ", v -> _2703095_Validator.requireNonBlank(v, "Product name"));
        _2703095_Category category = in.choose("Select the category:", _2703095_Category.values());
        double price = in.readPositiveDouble("Unit price (LKR): ");
        int quantity = in.readInt("Stock quantity: ", 0, 1000000);

        ctx.inventory.addProduct(new _2703095_Product(id, name, category, price, quantity));
        ctx.save();
        _2703095_ConsoleFormatter.success("Product " + id + " added.");
    }

    private void updateProduct() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("UPDATE PRODUCT DETAILS");
        _2703095_Product product = askForProduct();
        _2703095_ConsoleFormatter.printProducts(java.util.Collections.singletonList(product));
        System.out.println("Press Enter to keep a value unchanged.");
        String name = in.readLine("New name: ");
        _2703095_Category category = in.choose("New category:", _2703095_Category.values(), true);
        Double price = in.readOptionalPositiveDouble("New unit price (LKR): ");

        ctx.inventory.updateProduct(product.getProductId(), name.isEmpty() ? null : name, category, price);
        ctx.save();
        _2703095_ConsoleFormatter.success("Product " + product.getProductId() + " updated.");
    }

    private void updateStockQuantity() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("UPDATE STOCK QUANTITY");
        _2703095_Product product = askForProduct();
        System.out.println("Current stock: " + product.getStockQuantity() + " (" + product.getStockStatus() + ")");
        int quantity = in.readInt("New stock quantity: ", 0, 1000000);
        ctx.inventory.updateStockQuantity(product.getProductId(), quantity);
        ctx.save();
        _2703095_ConsoleFormatter.success("Stock updated. Status is now: " + product.getStockStatus());
    }

    private void updateStockStatus() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("UPDATE STOCK STATUS");
        _2703095_Product product = askForProduct();
        System.out.println("Current status: " + product.getStockStatus());
        _2703095_StockStatus status = in.choose("Select the new status:", _2703095_StockStatus.values());
        ctx.inventory.updateStockStatus(product.getProductId(), status);
        ctx.save();
        _2703095_ConsoleFormatter.success("Status of " + product.getProductId() + " is now " + status + ".");
    }

    private void removeProduct() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("REMOVE A PRODUCT");
        _2703095_Product product = askForProduct();
        if (in.confirm("Remove " + product.getName() + "?")) {
            ctx.inventory.removeProduct(product.getProductId());
            ctx.save();
            _2703095_ConsoleFormatter.success("Product removed.");
        } else {
            _2703095_ConsoleFormatter.info("Nothing was removed.");
        }
    }

    private void viewInventory() {
        _2703095_ConsoleFormatter.header("INVENTORY BY CATEGORY");
        _2703095_ConsoleFormatter.printInventoryByCategory(ctx.inventory.getInventoryByCategory());
    }

    private void searchProducts() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("SEARCH PRODUCTS");
        String keyword = in.readLine("Enter product ID or name: ");
        _2703095_ConsoleFormatter.printProducts(ctx.inventory.search(keyword));
    }

    private void viewCustomers() {
        _2703095_ConsoleFormatter.header("REGISTERED CUSTOMERS");
        _2703095_ConsoleFormatter.printCustomers(ctx.customers.getAllCustomers());
    }

    private void viewOrders() {
        _2703095_ConsoleFormatter.header("ALL ORDERS");
        _2703095_ConsoleFormatter.printOrders(ctx.orders.getAllOrders(), ctx.invoices, true);
    }

    private void updateOrderStatus() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("UPDATE ORDER STATUS");
        _2703095_ConsoleFormatter.printOrders(ctx.orders.getAllOrders(), ctx.invoices, true);
        String orderId = in.readLine("Order ID: ");
        _2703095_Order order = ctx.orders.getOrder(orderId);
        System.out.println("Current status of " + order.getOrderId() + ": " + order.getStatusName());
        if (in.confirm("Move this order to its next stage?")) {
            ctx.orders.advanceOrder(order.getOrderId());
            ctx.save();
            _2703095_ConsoleFormatter.success("Order " + order.getOrderId() + " is now " + order.getStatusName() + ".");
        } else {
            _2703095_ConsoleFormatter.info("Status unchanged.");
        }
    }

    private void viewInvoice() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("VIEW AN INVOICE");
        String orderId = in.readLine("Order ID: ");
        _2703095_Order order = ctx.orders.getOrder(orderId);
        System.out.println(ctx.invoices.generateInvoice(order).format());
    }

    private void viewActivityLog() {
        _2703095_ConsoleFormatter.header("ORDER ACTIVITY LOG (this session)");
        List<String> entries = ctx.orders.getAuditLogger().getEntries();
        if (entries.isEmpty()) {
            System.out.println("  (no activity yet)");
        }
        for (String entry : entries) {
            System.out.println("  " + entry);
        }
    }

    // Asks for a Product ID and finds the product (an error is shown if it does not exist)
    private _2703095_Product askForProduct() throws _2703095_ValidationException {
        String id = in.readLine("Product ID: ");
        return ctx.inventory.getProduct(id);
    }
}
