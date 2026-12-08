package freshmart.service;

import freshmart.exception._2703095_ValidationException;
import freshmart.model._2703095_Category;
import freshmart.model._2703095_Product;
import freshmart.model._2703095_StockStatus;
import freshmart.util._2703095_Validator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Product and inventory management (administrator) + browsing and
 * searching (customer). Products are kept in a HashMap keyed by Product ID
 **/
public class _2703095_InventoryService {

    private final Map<String, _2703095_Product> products = new HashMap<>();

    // ---------- Administrator functions ----------
    public void addProduct(_2703095_Product product) throws _2703095_ValidationException {
        if (products.containsKey(product.getProductId())) {
            throw new _2703095_ValidationException(
                    "A product with ID " + product.getProductId() + " already exists.");
        }
        products.put(product.getProductId(), product);
    }

    public _2703095_Product getProduct(String productId) throws _2703095_ValidationException {
        String id = _2703095_Validator.requireNonBlank(productId, "Product ID").toUpperCase();
        _2703095_Product product = products.get(id);
        if (product == null) {
            throw new _2703095_ValidationException("Product " + id + " was not found.");
        }
        return product;
    }

    public boolean productExists(String productId) {
        return productId != null && products.containsKey(productId.trim().toUpperCase());
    }

    
    public void updateProduct(String productId, String name, _2703095_Category category, Double unitPrice)
            throws _2703095_ValidationException {
        _2703095_Product product = getProduct(productId);
        // Validate everything first so a bad value doesn't change anything
        if (name != null) {
            _2703095_Validator.requireNonBlank(name, "Product name");
        }
        if (unitPrice != null) {
            _2703095_Validator.requirePositive(unitPrice, "Unit price");
        }
        if (name != null) {
            product.setName(name);
        }
        if (category != null) {
            product.setCategory(category);
        }
        if (unitPrice != null) {
            product.setUnitPrice(unitPrice);
        }
    }

    public _2703095_Product removeProduct(String productId) throws _2703095_ValidationException {
        _2703095_Product product = getProduct(productId);
        products.remove(product.getProductId());
        return product;
    }

    public void updateStockQuantity(String productId, int quantity) throws _2703095_ValidationException {
        getProduct(productId).setStockQuantity(quantity);
    }

    public void updateStockStatus(String productId, _2703095_StockStatus status)
            throws _2703095_ValidationException {
        getProduct(productId).setStockStatus(status);
    }

    // ---------- Viewing ----------
    public List<_2703095_Product> getAllProducts() {
        List<_2703095_Product> list = new ArrayList<>(products.values());
        list.sort(Comparator.comparing(_2703095_Product::getProductId));
        return list;
    }

    public List<_2703095_Product> getProductsByCategory(_2703095_Category category) {
        List<_2703095_Product> list = new ArrayList<>();
        for (_2703095_Product product : products.values()) {
            if (product.getCategory() == category) {
                list.add(product);
            }
        }
        list.sort(Comparator.comparing(_2703095_Product::getProductId));
        return list;
    }

    // Inventory grouped by category 
    public Map<_2703095_Category, List<_2703095_Product>> getInventoryByCategory() {
        Map<_2703095_Category, List<_2703095_Product>> inventory = new EnumMap<>(_2703095_Category.class);
        for (_2703095_Category category : _2703095_Category.values()) {
            inventory.put(category, getProductsByCategory(category));
        }
        return inventory;
    }

    // Search by product ID or by (part of) the product name, ignoring case
    public List<_2703095_Product> search(String keyword) throws _2703095_ValidationException {
        String key = _2703095_Validator.requireNonBlank(keyword, "Search keyword").toLowerCase();
        List<_2703095_Product> results = new ArrayList<>();
        for (_2703095_Product product : products.values()) {
            if (product.getProductId().toLowerCase().contains(key)
                    || product.getName().toLowerCase().contains(key)) {
                results.add(product);
            }
        }
        results.sort(Comparator.comparing(_2703095_Product::getProductId));
        return results;
    }

    public Collection<_2703095_Product> getProductCollection() {
        return products.values();
    }
}
