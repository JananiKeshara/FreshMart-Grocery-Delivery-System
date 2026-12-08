package freshmart.observer;

import freshmart.model._2703095_Order;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 2nd concrete observer: records every order change for the administrator.
 */
public class _2703095_AdminAuditLogger implements _2703095_OrderObserver {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<String> entries = new ArrayList<>();

    @Override
    public void update(_2703095_Order order, String message) {
        entries.add("[" + LocalDateTime.now().format(TIME_FORMAT) + "] " + message);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
