package freshmart.ui;

import freshmart.exception._2703095_InputEndedException;
import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Customer;
import freshmart.util._2703095_Validator;

/** The first screen: administrator login, customer login and customer registration. **/
public class _2703095_MainMenu {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private final _2703095_AppContext ctx;
    private final _2703095_InputReader in;

    public _2703095_MainMenu(_2703095_AppContext ctx, _2703095_InputReader in) {
        this.ctx = ctx;
        this.in = in;
    }

    public void run() {
        try {
            boolean running = true;
            while (running) {
                _2703095_ConsoleFormatter.header("FRESHMART GROCERY DELIVERY SYSTEM");
                System.out.println("  1. Administrator login");
                System.out.println("  2. Customer login");
                System.out.println("  3. Register as a new customer");
                System.out.println("  0. Exit");
                int choice = in.readInt("Enter choice: ", 0, 3);
                switch (choice) {
                    case 1: adminLogin(); break;
                    case 2: customerLogin(); break;
                    case 3: registerCustomer(); break;
                    default: running = false;
                }
            }
            ctx.save();
            System.out.println("Thank you for using FreshMart. Goodbye!");
        } catch (_2703095_InputEndedException e) {
            ctx.save();
            System.out.println();
            System.out.println("Input ended. Goodbye!");
        }
    }

    private void adminLogin() {
        _2703095_ConsoleFormatter.header("ADMINISTRATOR LOGIN");
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            String username = in.readLine("Username: ");
            String password = in.readLine("Password: ");
            if (username.equals(ADMIN_USERNAME) && password.equals(ADMIN_PASSWORD)) {
                new _2703095_AdminMenu(ctx, in).run();
                return;
            }
            _2703095_ConsoleFormatter.error("Wrong username or password. Attempt " + attempt
                    + " of " + MAX_LOGIN_ATTEMPTS + ".");
        }
        _2703095_ConsoleFormatter.error("Too many failed attempts. Returning to the main menu.");
    }

    private void customerLogin() {
        _2703095_ConsoleFormatter.header("CUSTOMER LOGIN");
        String nic = in.readLine("Enter your NIC: ");
        try {
            _2703095_Customer customer = ctx.customers.getCustomer(nic);
            _2703095_ConsoleFormatter.success("Welcome back, " + customer.getFullName() + "!");
            new _2703095_CustomerMenu(ctx, in, customer).run();
        } catch (_2703095_ValidationException e) {
            _2703095_ConsoleFormatter.error(e.getMessage());
        }
    }

    private void registerCustomer() {
        _2703095_ConsoleFormatter.header("REGISTER AS A NEW CUSTOMER");
        String nic = in.readValidated("NIC (9 digits + V, or 12 digits): ", value -> {
            String valid = _2703095_Validator.requireValidNic(value);
            if (ctx.customers.exists(valid)) {
                throw new _2703095_ValidationException("A customer with this NIC is already registered.");
            }
            return valid;
        });
        String name = in.readValidated("Full name: ", _2703095_Validator::requireValidName);
        String phone = in.readValidated("Contact number (e.g. 0771234567): ", _2703095_Validator::requireValidPhone);
        String address = in.readValidated("Delivery address: ", _2703095_Validator::requireValidAddress);
        String email = in.readValidated("Email address: ", _2703095_Validator::requireValidEmail);
        try {
            ctx.customers.register(new _2703095_Customer(nic, name, phone, address, email));
            ctx.save();
            _2703095_ConsoleFormatter.success("Registration complete. You can now log in with your NIC.");
        } catch (_2703095_ValidationException e) {
            _2703095_ConsoleFormatter.error(e.getMessage());
        }
    }
}
