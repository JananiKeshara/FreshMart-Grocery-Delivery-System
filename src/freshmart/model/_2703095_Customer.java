package freshmart.model;

import freshmart.exception._2703095_ValidationException;
import freshmart.util._2703095_Validator;

public class _2703095_Customer {

    private final String nic;                // unique, cannot change
    private String fullName;
    private String contactNumber;
    private String deliveryAddress;
    private String email;

    public _2703095_Customer(String nic, String fullName, String contactNumber,
                             String deliveryAddress, String email)
            throws _2703095_ValidationException {
        this.nic = _2703095_Validator.requireValidNic(nic);
        this.fullName = _2703095_Validator.requireValidName(fullName);
        this.contactNumber = _2703095_Validator.requireValidPhone(contactNumber);
        this.deliveryAddress = _2703095_Validator.requireValidAddress(deliveryAddress);
        this.email = _2703095_Validator.requireValidEmail(email);
    }

    public String getNic() { return nic; }
    public String getFullName() { return fullName; }
    public String getContactNumber() { return contactNumber; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getEmail() { return email; }

    public void setFullName(String fullName) throws _2703095_ValidationException {
        this.fullName = _2703095_Validator.requireValidName(fullName);
    }

    public void setContactNumber(String contactNumber) throws _2703095_ValidationException {
        this.contactNumber = _2703095_Validator.requireValidPhone(contactNumber);
    }

    public void setDeliveryAddress(String deliveryAddress) throws _2703095_ValidationException {
        this.deliveryAddress = _2703095_Validator.requireValidAddress(deliveryAddress);
    }

    public void setEmail(String email) throws _2703095_ValidationException {
        this.email = _2703095_Validator.requireValidEmail(email);
    }

    @Override
    public String toString() {
        return "Customer[NIC=" + nic + ", Name=" + fullName + ", Phone=" + contactNumber + "]";
    }
}
