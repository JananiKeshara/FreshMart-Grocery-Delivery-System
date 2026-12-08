package freshmart.observer;

import freshmart.model._2703095_Customer;
import freshmart.model._2703095_Order;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Concrete observer: inform a customer when the status of their order changes.
 * message is shown on screen (simulating an email/SMS) and keep in the
 * customer's inbox.
 **/
public class _2703095_CustomerNotifier implements _2703095_OrderObserver {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final _2703095_Customer customer;
    private final List<String> inbox = new ArrayList<>();

    public _2703095_CustomerNotifier(_2703095_Customer customer) {
        this.customer = customer;
    }

    @Override
    public void update(_2703095_Order order, String message) {
        inbox.add("[" + LocalDateTime.now().format(TIME_FORMAT) + "] " + message);
        System.out.println("   [NOTIFICATION -> " + customer.getEmail() + "] " + message);
    }

    public List<String> getInbox() {
        return Collections.unmodifiableList(inbox);
    }
}