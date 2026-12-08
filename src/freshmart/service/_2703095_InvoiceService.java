package freshmart.service;

import freshmart.model._2703095_Invoice;
import freshmart.model._2703095_Order;

/** Creates invoices from orders. **/
public class _2703095_InvoiceService {

    private final _2703095_BillingService billingService;

    public _2703095_InvoiceService(_2703095_BillingService billingService) {
        this.billingService = billingService;
    }

    public _2703095_Invoice generateInvoice(_2703095_Order order) {
        String number = "INV-" + order.getOrderId().replace("ORD-", "");
        return new _2703095_Invoice(number, order, billingService.calculateBill(order));
    }

    public double getFinalAmount(_2703095_Order order) {
        return billingService.calculateBill(order).getAmount();
    }
}
