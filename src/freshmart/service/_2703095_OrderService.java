package freshmart.service;

import freshmart.builder._2703095_OrderBuilder;
import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Customer;
import freshmart.model._2703095_Order;
import freshmart.model._2703095_OrderLine;
import freshmart.model._2703095_Product;
import freshmart.observer._2703095_AdminAuditLogger;
import freshmart.observer._2703095_CustomerNotifier;
import freshmart.strategy._2703095_PricingStrategyRegistry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Places, tracks, advances and cancels orders.
 * Data structures: LinkedHashMap (orders in the order they were placed),
 * HashMap of lists and HashMap.
 */
public class _2703095_OrderService {

    private final _2703095_InventoryService inventoryService;
    private final _2703095_PricingStrategyRegistry registry;
    private final _2703095_AdminAuditLogger auditLogger = new _2703095_AdminAuditLogger();

    private final Map<String, _2703095_Order> orders = new LinkedHashMap<>();
    private final Map<String, List<_2703095_Order>> ordersByCustomer = new HashMap<>();
    private final Map<String, _2703095_CustomerNotifier> notifiers = new HashMap<>();
    private int orderCounter = 0;

    public _2703095_OrderService(_2703095_InventoryService inventoryService,
    _2703095_PricingStrategyRegistry registry) {
        this.inventoryService = inventoryService;
        this.registry = registry;
    }

    // A fresh builder; the order ID is assigned only when the order is placed
    public _2703095_OrderBuilder newOrderBuilder() {
        return new _2703095_OrderBuilder(registry);
    }

    // Validates (via the builder), reserves stock, registers observers, notifies the customer
    public _2703095_Order placeOrder(_2703095_OrderBuilder builder) throws _2703095_ValidationException {
        builder.orderId(peekNextOrderId());
        _2703095_Order order = builder.build();

        // Check every product again before changing any stock
        for (_2703095_OrderLine line : order.getLines()) {
            _2703095_Product product = inventoryService.getProduct(line.getProductId());
            if (!product.hasEnoughStock(line.getQuantity())) {
                throw new _2703095_ValidationException(
                        "Insufficient stock for " + product.getName() + " (available: "
                                + product.getStockQuantity() + ").");
            }
        }
        for (_2703095_OrderLine line : order.getLines()) {
            inventoryService.getProduct(line.getProductId()).reduceStock(line.getQuantity());
        }

        orderCounter++;
        register(order);
        order.notifyObservers("Order " + order.getOrderId() + " has been placed for delivery on "
                + order.getDeliveryDate() + " (" + order.getTimeSlot() + ").");
        return order;
    }

    // Adds an order loaded from the CSV file (no notification is sent)
    public void restoreOrder(_2703095_Order order) {
        register(order);
        try {
            int number = Integer.parseInt(order.getOrderId().replace("ORD-", ""));
            orderCounter = Math.max(orderCounter, number);
        } catch (NumberFormatException ignored) {
            // ID in an unexpected format
        }
    }

    private void register(_2703095_Order order) {
        orders.put(order.getOrderId(), order);
        String nic = order.getCustomer().getNic();
        List<_2703095_Order> history = ordersByCustomer.get(nic);
        if (history == null) {
            history = new ArrayList<>();
            ordersByCustomer.put(nic, history);
        }
        history.add(order);
        // OBSERVER pattern: attach the customer's notifier and the admin audit log
        order.addObserver(getNotifier(order.getCustomer()));
        order.addObserver(auditLogger);
    }

    public String peekNextOrderId() {
        return String.format("ORD-%04d", orderCounter + 1);
    }

    public _2703095_Order getOrder(String orderId) throws _2703095_ValidationException {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new _2703095_ValidationException("Order ID cannot be empty.");
        }
        _2703095_Order order = orders.get(orderId.trim().toUpperCase());
        if (order == null) {
            throw new _2703095_ValidationException("Order " + orderId.trim().toUpperCase() + " was not found.");
        }
        return order;
    }

    public List<_2703095_Order> getOrderHistory(String nic) {
        List<_2703095_Order> history = ordersByCustomer.get(nic);
        if (history == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(history);
    }

    public List<_2703095_Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    // Customer cancels their own order; the STATE decides whether it is allowed
    public _2703095_Order cancelOrder(String nic, String orderId) throws _2703095_ValidationException {
        _2703095_Order order = getOrder(orderId);
        if (!order.getCustomer().getNic().equals(nic)) {
            throw new _2703095_ValidationException("Order " + order.getOrderId() + " does not belong to you.");
        }
        order.cancel();   // throws if the order is Out for Delivery, Delivered or Cancelled
        // Cancelled: put the stock back
        for (_2703095_OrderLine line : order.getLines()) {
            if (inventoryService.productExists(line.getProductId())) {
                inventoryService.getProduct(line.getProductId()).increaseStock(line.getQuantity());
            }
        }
        return order;
    }

    // Administrator moves an order to its next status
    public _2703095_Order advanceOrder(String orderId) throws _2703095_ValidationException {
        _2703095_Order order = getOrder(orderId);
        order.advance();
        return order;
    }

    public _2703095_CustomerNotifier getNotifier(_2703095_Customer customer) {
        _2703095_CustomerNotifier notifier = notifiers.get(customer.getNic());
        if (notifier == null) {
            notifier = new _2703095_CustomerNotifier(customer);
            notifiers.put(customer.getNic(), notifier);
        }
        return notifier;
    }

    public _2703095_AdminAuditLogger getAuditLogger() {
        return auditLogger;
    }
}
