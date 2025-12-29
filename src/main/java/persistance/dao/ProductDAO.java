package persistance.dao;

import domain.AbstractUser;
import domain.Product;

import java.util.List;

public interface ProductDAO {

    Product getById(long id);

    List<Product> getAll();

    List<Product> getByProviderUsername(String username);

    void add(Product product);

    void update(Product product);

    void delete(long id);
}
