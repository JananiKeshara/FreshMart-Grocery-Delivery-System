package freshmart.util;

import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Category;
import freshmart.model._2703095_Customer;
import freshmart.model._2703095_Order;
import freshmart.model._2703095_OrderLine;
import freshmart.model._2703095_Product;
import freshmart.model._2703095_StockStatus;
import freshmart.model._2703095_TimeSlot;
import freshmart.service._2703095_CustomerService;
import freshmart.service._2703095_InventoryService;
import freshmart.service._2703095_OrderService;
import freshmart.state._2703095_OrderStateFactory;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves and loads all data as CSV files in the data/ folder
 * products.csv, customers.csv, orders.csv and order_lines.csv.
 * Rows that cannot be read are skipped with a warning instead of crashing the program.
 */
public class _2703095_DataStore {

    private final Path dataDir;
    private final _2703095_InventoryService inventory;
    private final _2703095_CustomerService customers;
    private final _2703095_OrderService orders;

    public _2703095_DataStore(String folder, _2703095_InventoryService inventory,
                              _2703095_CustomerService customers, _2703095_OrderService orders) {
        this.dataDir = Paths.get(folder);
        this.inventory = inventory;
        this.customers = customers;
        this.orders = orders;
    }

    public boolean hasSavedData() {
        return Files.exists(dataDir.resolve("products.csv"));
    }

    // ---------------- SAVE ----------------
    public void saveAll() throws IOException {
        Files.createDirectories(dataDir);

        List<String> productRows = new ArrayList<>();
        productRows.add("productId,name,category,unitPrice,stockQuantity,stockStatus");
        for (_2703095_Product p : inventory.getAllProducts()) {
            productRows.add(_2703095_CsvUtil.join(p.getProductId(), p.getName(), p.getCategory().name(),
                    String.valueOf(p.getUnitPrice()), String.valueOf(p.getStockQuantity()),
                    p.getStockStatus().name()));
        }
        write("products.csv", productRows);

        List<String> customerRows = new ArrayList<>();
        customerRows.add("nic,fullName,contactNumber,deliveryAddress,email");
        for (_2703095_Customer c : customers.getAllCustomers()) {
            customerRows.add(_2703095_CsvUtil.join(c.getNic(), c.getFullName(), c.getContactNumber(),
                    c.getDeliveryAddress(), c.getEmail()));
        }
        write("customers.csv", customerRows);

        List<String> orderRows = new ArrayList<>();
        orderRows.add("orderId,nic,deliveryDate,timeSlot,status,placedAt");
        List<String> lineRows = new ArrayList<>();
        lineRows.add("orderId,productId,productName,category,unitPrice,quantity");
        for (_2703095_Order o : orders.getAllOrders()) {
            orderRows.add(_2703095_CsvUtil.join(o.getOrderId(), o.getCustomer().getNic(),
                    o.getDeliveryDate().toString(), o.getTimeSlot().name(), o.getStatusName(),
                    o.getPlacedAt().toString()));
            for (_2703095_OrderLine l : o.getLines()) {
                lineRows.add(_2703095_CsvUtil.join(o.getOrderId(), l.getProductId(), l.getProductName(),
                        l.getCategory().name(), String.valueOf(l.getUnitPrice()),
                        String.valueOf(l.getQuantity())));
            }
        }
        write("orders.csv", orderRows);
        write("order_lines.csv", lineRows);
    }

    private void write(String fileName, List<String> rows) throws IOException {
        Files.write(dataDir.resolve(fileName), rows, StandardCharsets.UTF_8);
    }

    // ---------------- LOAD ----------------
    public void loadAll() throws IOException {
        loadProducts();
        loadCustomers();
        loadOrders();
    }

    private List<List<String>> readRows(String fileName) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        Path file = dataDir.resolve(fileName);
        if (!Files.exists(file)) {
            return rows;
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {          // line 0 is the header
            if (!lines.get(i).trim().isEmpty()) {
                rows.add(_2703095_CsvUtil.parseLine(lines.get(i)));
            }
        }
        return rows;
    }

    private void loadProducts() throws IOException {
        for (List<String> r : readRows("products.csv")) {
            try {
                _2703095_Product p = new _2703095_Product(r.get(0), r.get(1),
                        _2703095_Category.valueOf(r.get(2)), Double.parseDouble(r.get(3)),
                        Integer.parseInt(r.get(4)));
                p.setStockStatus(_2703095_StockStatus.valueOf(r.get(5)));
                inventory.addProduct(p);
            } catch (Exception e) {
                System.out.println("Warning: skipped an invalid product row (" + describe(e) + ")");
            }
        }
    }

    private void loadCustomers() throws IOException {
        for (List<String> r : readRows("customers.csv")) {
            try {
                customers.register(new _2703095_Customer(r.get(0), r.get(1), r.get(2), r.get(3), r.get(4)));
            } catch (Exception e) {
                System.out.println("Warning: skipped an invalid customer row (" + describe(e) + ")");
            }
        }
    }

    private void loadOrders() throws IOException {
        // Group the order lines by order ID first
        Map<String, List<_2703095_OrderLine>> linesByOrder = new LinkedHashMap<>();
        for (List<String> r : readRows("order_lines.csv")) {
            try {
                _2703095_OrderLine line = new _2703095_OrderLine(r.get(1), r.get(2),
                        _2703095_Category.valueOf(r.get(3)), Double.parseDouble(r.get(4)),
                        Integer.parseInt(r.get(5)));
                List<_2703095_OrderLine> list = linesByOrder.get(r.get(0));
                if (list == null) {
                    list = new ArrayList<>();
                    linesByOrder.put(r.get(0), list);
                }
                list.add(line);
            } catch (Exception e) {
                System.out.println("Warning: skipped an invalid order line row (" + describe(e) + ")");
            }
        }
        for (List<String> r : readRows("orders.csv")) {
            try {
                _2703095_Customer customer = customers.getCustomer(r.get(1));
                List<_2703095_OrderLine> lines = linesByOrder.get(r.get(0));
                if (lines == null) {
                    throw new IllegalStateException("order " + r.get(0) + " has no lines");
                }
                orders.restoreOrder(new _2703095_Order(r.get(0), customer, lines,
                        LocalDate.parse(r.get(2)), _2703095_TimeSlot.valueOf(r.get(3)),
                        _2703095_OrderStateFactory.fromName(r.get(4)), LocalDateTime.parse(r.get(5))));
            } catch (Exception e) {
                System.out.println("Warning: skipped an invalid order row (" + describe(e) + ")");
            }
        }
    }

    // Short, version independent description of why a row was skipped
    private static String describe(Exception e) {
        if (e instanceof _2703095_ValidationException || e instanceof IllegalStateException) {
            return e.getMessage();
        }
        return e.getClass().getSimpleName();
    }
}
