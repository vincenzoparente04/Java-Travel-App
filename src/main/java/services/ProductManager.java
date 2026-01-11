package services;

import domain.Product;
import persistance.dao.product.ProductDAO;
import persistance.factory.AbstractFactory;

import java.util.List;

public class ProductManager {

    private static ProductManager instance;

    private final AbstractFactory factory;

    private ProductManager() {
        this.factory = AbstractFactory.getInstance();
    }

    public static ProductManager getInstance() {
        if (instance == null) {
            instance = new ProductManager();
        }
        return instance;
    }

    public List<Product> getAllProducts() {
        ProductDAO dao = factory.getProductDAO();
        return dao.getAll();
    }

    public boolean addProduct(String providerUsername, String name, String description, double price) {
        if (providerUsername == null || providerUsername.isBlank()) return false;
        if (name == null || name.isBlank()) return false;
        if (price < 0) return false;

        ProductDAO dao = factory.getProductDAO();

        Product p = new Product(
                0L,
                providerUsername,
                name,
                description,
                price
        );

        dao.add(p);
        return true;
    }
}
