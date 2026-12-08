package freshmart.model;

import freshmart.exception._2703095_ValidationException;
import freshmart.observer._2703095_OrderObserver;
import freshmart.state._2703095_OrderState;
import freshmart.util._2703095_MoneyUtil;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A delivery order.
 * Observer pattern (customers are notified of changes).
 *  CONTEXT of the State pattern (its behaviour depends on its current state).
 **/
public class _2703095_Order {

    private final String orderId;
    private final _2703095_Customer customer;
    private final List<_2703095_OrderLine> lines;
    private final LocalDate deliveryDate;
    private final _2703095_TimeSlot timeSlot;
    private final LocalDateTime placedAt;

    private _2703095_OrderState state;
    private final List<_2703095_OrderObserver> observers = new ArrayList<>();

    public _2703095_Order(String orderId, _2703095_Customer customer,
                          List<_2703095_OrderLine> lines, LocalDate deliveryDate,
                          _2703095_TimeSlot timeSlot, _2703095_OrderState initialState,
                          LocalDateTime placedAt) {
        this.orderId = orderId;
        this.customer = customer;
        this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
        this.deliveryDate = deliveryDate;
        this.timeSlot = timeSlot;
        this.state = initialState;
        this.placedAt = placedAt;
    }

    // ---------- Getters ----------
    public String getOrderId() { return orderId; }
    public _2703095_Customer getCustomer() { return customer; }
    public List<_2703095_OrderLine> getLines() { return lines; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public _2703095_TimeSlot getTimeSlot() { return timeSlot; }
    public LocalDateTime getPlacedAt() { return placedAt; }
    public _2703095_OrderState getState() { return state; }
    public String getStatusName() { return state.getName(); }

    // ---------- Totals ----------
    // Sum of (Unit Price x Quantity) for every line
    public double getProductTotal() {
        double total = 0;
        for (_2703095_OrderLine line : lines) {
            total += line.getLineTotal();
        }
        return _2703095_MoneyUtil.round(total);
    }

    // Product value grouped by category 
    public Map<_2703095_Category, Double> getCategorySubtotals() {
        Map<_2703095_Category, Double> subtotals = new EnumMap<>(_2703095_Category.class);
        for (_2703095_OrderLine line : lines) {
            double current = subtotals.containsKey(line.getCategory())
                    ? subtotals.get(line.getCategory()) : 0.0;
            subtotals.put(line.getCategory(), _2703095_MoneyUtil.round(current + line.getLineTotal()));
        }
        return subtotals;
    }

    // ---------- STATE pattern ----------
    public void advance() throws _2703095_ValidationException {
        state.next(this);
    }

    public void cancel() throws _2703095_ValidationException {
        state.cancel(this);
    }

    // Called by the state classes >> Changing state automatically notifies observers.
    public void changeState(_2703095_OrderState newState) {
        String oldName = state.getName();
        this.state = newState;
        notifyObservers("Order " + orderId + " status changed: " + oldName + " -> " + newState.getName());
    }

    // ---------- OBSERVER pattern----------
    public void addObserver(_2703095_OrderObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(_2703095_OrderObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String message) {
        for (_2703095_OrderObserver observer : observers) {
            observer.update(this, message);
        }
    }

    @Override
    public String toString() {
        return String.format("%s | Delivery: %s (%s) | Items: %d | Product total: LKR %s | Status: %s",
                orderId, deliveryDate, timeSlot, lines.size(),
                _2703095_MoneyUtil.format(getProductTotal()), getStatusName());
    }
}
