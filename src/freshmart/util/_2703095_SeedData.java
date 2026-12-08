package freshmart.util;

import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Category;
import freshmart.model._2703095_Customer;
import freshmart.model._2703095_Product;
import freshmart.service._2703095_CustomerService;
import freshmart.service._2703095_InventoryService;

/** Sample data used the first time the system runs. **/
public final class _2703095_SeedData {

    private _2703095_SeedData() {
    }

    public static void load(_2703095_InventoryService inventory, _2703095_CustomerService customers)
            throws _2703095_ValidationException {
        _2703095_Category veg = _2703095_Category.VEGETABLES;
        _2703095_Category fruit = _2703095_Category.FRUITS;
        _2703095_Category dairy = _2703095_Category.DAIRY;
        _2703095_Category home = _2703095_Category.HOUSEHOLD_ESSENTIALS;

        inventory.addProduct(new _2703095_Product("VEG-001", "Carrot 1kg", veg, 250.00, 80));
        inventory.addProduct(new _2703095_Product("VEG-002", "Tomato 1kg", veg, 320.00, 60));
        inventory.addProduct(new _2703095_Product("VEG-003", "Beans 500g", veg, 280.00, 8));     // Low Stock
        inventory.addProduct(new _2703095_Product("VEG-004", "Potato 1kg", veg, 260.00, 100));

        inventory.addProduct(new _2703095_Product("FRT-001", "Banana 1kg", fruit, 300.00, 70));
        inventory.addProduct(new _2703095_Product("FRT-002", "Apple 1kg", fruit, 650.00, 40));
        inventory.addProduct(new _2703095_Product("FRT-003", "Papaya 1kg", fruit, 280.00, 0));   // Out of Stock
        inventory.addProduct(new _2703095_Product("FRT-004", "Orange 1kg", fruit, 700.00, 50));

        inventory.addProduct(new _2703095_Product("DRY-001", "Fresh Milk 1L", dairy, 420.00, 60));
        inventory.addProduct(new _2703095_Product("DRY-002", "Cheese 200g", dairy, 950.00, 30));
        inventory.addProduct(new _2703095_Product("DRY-003", "Yoghurt 4 Pack", dairy, 480.00, 45));
        inventory.addProduct(new _2703095_Product("DRY-004", "Butter 200g", dairy, 1100.00, 25));

        inventory.addProduct(new _2703095_Product("HHE-001", "Dish Soap 500ml", home, 520.00, 50));
        inventory.addProduct(new _2703095_Product("HHE-002", "Laundry Powder 1kg", home, 1200.00, 40));
        inventory.addProduct(new _2703095_Product("HHE-003", "Toilet Paper 10 Pack", home, 1800.00, 35));
        inventory.addProduct(new _2703095_Product("HHE-004", "Floor Cleaner 1L", home, 950.00, 30));

        customers.register(new _2703095_Customer("200012345678", "Kamal Perera", "0771234567",
                "12 Galle Road, Colombo 03", "kamal@example.com"));
        customers.register(new _2703095_Customer("951234567V", "Nimali Silva", "0712345678",
                "5 Temple Road, Kandy", "nimali@example.com"));
        customers.register(new _2703095_Customer("198812345678", "Ruwan Fernando", "0759876543",
                "88 Lake Drive, Negombo", "ruwan@example.com"));
    }
}
