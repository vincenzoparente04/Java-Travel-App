package persistance.dao.product;

import domain.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import persistance.DataAccessException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAOPostgres implements ProductDAO {

    private static final Logger log = LoggerFactory.getLogger(ProductDAOPostgres.class);

    private static final String COLUMNS = "id, provider_username, name, description, price";

    private final DataSource dataSource;

    public ProductDAOPostgres(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getLong("id"),
                rs.getString("provider_username"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getDouble("price")
        );
    }

    @Override
    public Product getById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM products WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            log.error("Failed to load product {}", id, e);
            throw new DataAccessException("Failed to load product " + id, e);
        }
    }

    @Override
    public List<Product> getAll() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM products";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("Failed to load products", e);
            throw new DataAccessException("Failed to load products", e);
        }
        return list;
    }

    @Override
    public List<Product> getByProviderUsername(String username) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM products WHERE provider_username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load products of provider {}", username, e);
            throw new DataAccessException("Failed to load products of provider " + username, e);
        }
        return list;
    }

    @Override
    public void add(Product product) {
        String sql = "INSERT INTO products (provider_username, name, description, price) VALUES (?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, product.getProviderUsername());
            stmt.setString(2, product.getName());
            stmt.setString(3, product.getDescription());
            stmt.setDouble(4, product.getPrice());
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to insert product {}", product.getName(), e);
            throw new DataAccessException("Failed to insert product " + product.getName(), e);
        }
    }

    @Override
    public void update(Product product) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setDouble(3, product.getPrice());
            stmt.setLong(4, product.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to update product {}", product.getId(), e);
            throw new DataAccessException("Failed to update product " + product.getId(), e);
        }
    }

    @Override
    public void delete(long id) {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to delete product {}", id, e);
            throw new DataAccessException("Failed to delete product " + id, e);
        }
    }
}
