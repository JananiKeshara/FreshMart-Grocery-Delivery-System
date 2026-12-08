package freshmart.service;

import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Customer;
import freshmart.util._2703095_Validator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Customer registration and account maintenance.
 * Customers are kept in a HashMap keyed by NIC, so a duplicate registration
 * is detected.
 **/
public class _2703095_CustomerService {

    private final Map<String, _2703095_Customer> customers = new HashMap<>();

    public void register(_2703095_Customer customer) throws _2703095_ValidationException {
        if (customers.containsKey(customer.getNic())) {
            throw new _2703095_ValidationException(
                    "A customer with NIC " + customer.getNic() + " is already registered.");
        }
        customers.put(customer.getNic(), customer);
    }

    public _2703095_Customer getCustomer(String nic) throws _2703095_ValidationException {
        String key = _2703095_Validator.requireValidNic(nic);
        _2703095_Customer customer = customers.get(key);
        if (customer == null) {
            throw new _2703095_ValidationException("No customer is registered with NIC " + key + ".");
        }
        return customer;
    }

    public boolean exists(String nic) {
        return nic != null && customers.containsKey(nic.trim().toUpperCase());
    }

    // A null or blank = "keep the current value".
    // All new values are validated before changed.
    public void updateCustomer(String nic, String fullName, String contactNumber,
                               String deliveryAddress, String email) throws _2703095_ValidationException {
        _2703095_Customer customer = getCustomer(nic);
        String newName = isBlank(fullName) ? null : _2703095_Validator.requireValidName(fullName);
        String newPhone = isBlank(contactNumber) ? null : _2703095_Validator.requireValidPhone(contactNumber);
        String newAddress = isBlank(deliveryAddress) ? null : _2703095_Validator.requireValidAddress(deliveryAddress);
        String newEmail = isBlank(email) ? null : _2703095_Validator.requireValidEmail(email);
        if (newName != null) { customer.setFullName(newName); }
        if (newPhone != null) { customer.setContactNumber(newPhone); }
        if (newAddress != null) { customer.setDeliveryAddress(newAddress); }
        if (newEmail != null) { customer.setEmail(newEmail); }
    }

    public List<_2703095_Customer> getAllCustomers() {
        List<_2703095_Customer> list = new ArrayList<>(customers.values());
        list.sort(Comparator.comparing(_2703095_Customer::getNic));
        return list;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}