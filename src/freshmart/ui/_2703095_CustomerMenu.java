package freshmart.ui;

import freshmart.builder._2703095_OrderBuilder;
import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Category;
import freshmart.model._2703095_Customer;
import freshmart.model._2703095_Order;
import freshmart.model._2703095_Product;
import freshmart.model._2703095_TimeSlot;
import java.time.LocalDate;
import java.util.List;

/** The customer's menu: browse, order, track, cancel, invoices and account details. */
public class _2703095_CustomerMenu {

    private final _2703095_AppContext ctx;
    private final _2703095_InputReader in;
    private final _2703095_Customer customer;

    public _2703095_CustomerMenu(_2703095_AppContext ctx, _2703095_InputReader in, _2703095_Customer customer) {
        this.ctx = ctx;
        this.in = in;
        this.customer = customer;
    }

    public void run() {
        boolean running = true;
        while (running) {
            _2703095_ConsoleFormatter.header("CUSTOMER MENU  -  " + customer.getFullName());
            System.out.println("  1. Browse products by category");
            System.out.println("  2. Search products");
            System.out.println("  3. Place a new order");
            System.out.println("  4. View my orders");
            System.out.println("  5. Cancel an order");
            System.out.println("  6. View an invoice");
            System.out.println("  7. View my notifications");
            System.out.println("  8. My account details");
            System.out.println("  0. Logout");
            int choice = in.readInt("Enter choice: ", 0, 8);
            try {
                switch (choice) {
                    case 1: browseByCategory(); break;
                    case 2: searchProducts(); break;
                    case 3: placeOrder(); break;
                    case 4: viewMyOrders(); break;
                    case 5: cancelOrder(); break;
                    case 6: viewInvoice(); break;
                    case 7: viewNotifications(); break;
                    case 8: manageAccount(); break;
                    default: running = false;
                }
            } catch (_2703095_ValidationException e) {
                _2703095_ConsoleFormatter.error(e.getMessage());
            }
        }
    }

    private void browseByCategory() {
        _2703095_ConsoleFormatter.header("BROWSE PRODUCTS");
        _2703095_Category category = in.choose("Select a category:", _2703095_Category.values());
        System.out.println();
        System.out.println(">> " + category.toString().toUpperCase());
        _2703095_ConsoleFormatter.printProducts(ctx.inventory.getProductsByCategory(category));
        System.out.println("Only products marked 'In Stock' can be ordered.");
    }

    private void searchProducts() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("SEARCH PRODUCTS");
        String keyword = in.readLine("Enter product ID or name: ");
        _2703095_ConsoleFormatter.printProducts(ctx.inventory.search(keyword));
    }

    // ---------------- Place an order (BUILDER pattern) ----------------
    private void placeOrder() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("PLACE A NEW ORDER");
        _2703095_ConsoleFormatter.printInventoryByCategory(ctx.inventory.getInventoryByCategory());

        _2703095_OrderBuilder builder = ctx.orders.newOrderBuilder().customer(customer);
        boolean dateChosen = false;
        boolean slotChosen = false;
        int items = 0;
        _2703095_Order preview;

        while (true) {
            items += addProducts(builder);
            if (items == 0) {
                _2703095_ConsoleFormatter.error("An order must contain at least one product.");
                if (!in.confirm("Try again?")) {
                    _2703095_ConsoleFormatter.info("Order cancelled.");
                    return;
                }
                continue;
            }
            if (!dateChosen) {
                chooseDeliveryDate(builder);
                dateChosen = true;
            }
            if (!slotChosen) {
                builder.timeSlot(in.choose("Select a delivery time slot:", _2703095_TimeSlot.values()));
                slotChosen = true;
            }
            try {
                preview = builder.orderId(ctx.orders.peekNextOrderId()).build();
                break;
            } catch (_2703095_ValidationException e) {
                _2703095_ConsoleFormatter.error(e.getMessage());
                if (!in.confirm("Add more products to fix this?")) {
                    _2703095_ConsoleFormatter.info("Order cancelled.");
                    return;
                }
            }
        }

        _2703095_ConsoleFormatter.header("ORDER SUMMARY (not placed yet)");
        System.out.println(ctx.invoices.generateInvoice(preview).format());
        if (in.confirm("Place this order?")) {
            _2703095_Order placed = ctx.orders.placeOrder(builder);
            ctx.save();
            _2703095_ConsoleFormatter.success("Order " + placed.getOrderId() + " placed successfully.");
        } else {
            _2703095_ConsoleFormatter.info("Order was not placed.");
        }
    }

    // Returns how many products were added in this pass
    private int addProducts(_2703095_OrderBuilder builder) {
        int added = 0;
        System.out.println();
        System.out.println("Add products to your order. Press Enter on the Product ID when you are finished.");
        while (true) {
            String id = in.readLine("Product ID: ");
            if (id.isEmpty()) {
                return added;
            }
            try {
                _2703095_Product product = ctx.inventory.getProduct(id);
                int quantity = in.readInt("Quantity of " + product.getName() + ": ", 1, 100000);
                builder.addProduct(product, quantity);
                added++;
                _2703095_ConsoleFormatter.success("Added " + quantity + " x " + product.getName() + ".");
            } catch (_2703095_ValidationException e) {
                _2703095_ConsoleFormatter.error(e.getMessage());
            }
        }
    }

    private void chooseDeliveryDate(_2703095_OrderBuilder builder) {
        LocalDate earliest = LocalDate.now().plusDays(1);
        while (true) {
            LocalDate date = in.readDate("Delivery date (yyyy-MM-dd, earliest " + earliest + "): ");
            try {
                builder.deliveryDate(date);
                return;
            } catch (_2703095_ValidationException e) {
                _2703095_ConsoleFormatter.error(e.getMessage());
            }
        }
    }

    // ---------------- Orders ----------------
    private void viewMyOrders() {
        _2703095_ConsoleFormatter.header("MY ORDERS");
        _2703095_ConsoleFormatter.printOrders(ctx.orders.getOrderHistory(customer.getNic()), ctx.invoices, false);
    }

    private void cancelOrder() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("CANCEL AN ORDER");
        List<_2703095_Order> mine = ctx.orders.getOrderHistory(customer.getNic());
        _2703095_ConsoleFormatter.printOrders(mine, ctx.invoices, false);
        if (mine.isEmpty()) {
            return;
        }
        String orderId = in.readLine("Order ID to cancel: ");
        if (in.confirm("Cancel order " + orderId.toUpperCase() + "?")) {
            _2703095_Order order = ctx.orders.cancelOrder(customer.getNic(), orderId);
            ctx.save();
            _2703095_ConsoleFormatter.success("Order " + order.getOrderId() + " has been cancelled.");
        } else {
            _2703095_ConsoleFormatter.info("The order was not cancelled.");
        }
    }

    private void viewInvoice() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("VIEW AN INVOICE");
        String orderId = in.readLine("Order ID: ");
        _2703095_Order order = ctx.orders.getOrder(orderId);
        if (!order.getCustomer().getNic().equals(customer.getNic())) {
            throw new _2703095_ValidationException("Order " + order.getOrderId() + " does not belong to you.");
        }
        System.out.println(ctx.invoices.generateInvoice(order).format());
    }

    private void viewNotifications() {
        _2703095_ConsoleFormatter.header("MY NOTIFICATIONS (this session)");
        List<String> inbox = ctx.orders.getNotifier(customer).getInbox();
        if (inbox.isEmpty()) {
            System.out.println("  (no notifications yet)");
        }
        for (String message : inbox) {
            System.out.println("  " + message);
        }
    }

    // ---------------- Account ----------------
    private void manageAccount() throws _2703095_ValidationException {
        _2703095_ConsoleFormatter.header("MY ACCOUNT");
        _2703095_ConsoleFormatter.printCustomerDetails(customer);
        if (!in.confirm("Update your details?")) {
            return;
        }
        System.out.println("Press Enter to keep a value unchanged.");
        String name = in.readLine("New full name: ");
        String phone = in.readLine("New contact number: ");
        String address = in.readLine("New delivery address: ");
        String email = in.readLine("New email address: ");
        ctx.customers.updateCustomer(customer.getNic(), name, phone, address, email);
        ctx.save();
        _2703095_ConsoleFormatter.success("Your details were updated.");
        _2703095_ConsoleFormatter.printCustomerDetails(customer);
    }
}
