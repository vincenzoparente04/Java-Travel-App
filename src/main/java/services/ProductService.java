package services;

import domain.Product;
import persistance.dao.product.ProductDAO;

import java.util.List;

public class ProductService {

    private final ProductDAO productDAO;

    public ProductService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    public List<Product> getAllProducts() {
        return productDAO.getAll();
    }

    public boolean addProduct(String providerUsername, String name, String description, double price) {
        if (providerUsername == null || providerUsername.isBlank()) return false;
        if (name == null || name.isBlank()) return false;
        if (price < 0) return false;

        productDAO.add(new Product(0L, providerUsername, name, description, price));
        return true;
    }
}
