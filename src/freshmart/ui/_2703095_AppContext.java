package freshmart.ui;

import freshmart.exception._2703095_ValidationException;
import freshmart.service._2703095_BillingService;
import freshmart.service._2703095_CustomerService;
import freshmart.service._2703095_InventoryService;
import freshmart.service._2703095_InvoiceService;
import freshmart.service._2703095_OrderService;
import freshmart.strategy._2703095_PricingStrategyRegistry;
import freshmart.util._2703095_DataStore;
import freshmart.util._2703095_SeedData;
import java.io.IOException;

/**
 * Creates every service and shares them with the menus
 **/
public class _2703095_AppContext {

    public final _2703095_PricingStrategyRegistry registry = new _2703095_PricingStrategyRegistry();
    public final _2703095_InventoryService inventory = new _2703095_InventoryService();
    public final _2703095_CustomerService customers = new _2703095_CustomerService();
    public final _2703095_OrderService orders = new _2703095_OrderService(inventory, registry);
    public final _2703095_BillingService billing = new _2703095_BillingService(registry);
    public final _2703095_InvoiceService invoices = new _2703095_InvoiceService(billing);
    private final _2703095_DataStore store;

    public _2703095_AppContext(String dataFolder) throws _2703095_ValidationException, IOException {
        store = new _2703095_DataStore(dataFolder, inventory, customers, orders);
        if (store.hasSavedData()) {
            store.loadAll();
            _2703095_ConsoleFormatter.info("Data loaded from the '" + dataFolder + "' folder.");
        } else {
            _2703095_SeedData.load(inventory, customers);
            store.saveAll();
            _2703095_ConsoleFormatter.info("First run: sample data created in the '" + dataFolder + "' folder.");
        }
    }

    // Called after every change 
    public void save() {
        try {
            store.saveAll();
        } catch (IOException e) {
            _2703095_ConsoleFormatter.error("Could not save data: " + e.getMessage());
        }
    }
}
