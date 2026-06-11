package ui.product;

import domain.User;
import domain.Product;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import sealytravel.Session;
import services.CartService;
import services.ProductService;
import ui.util.Async;

import java.time.LocalDate;

public class StoreController {

    @FXML private TableView<Product> productsTable;
    @FXML private TableColumn<Product, String> nameCol;
    @FXML private TableColumn<Product, Double> priceCol;
    @FXML private TableColumn<Product, String> providerCol;

    @FXML private DatePicker datePicker;

    @FXML private TextField newNameField;
    @FXML private TextField newDescField;
    @FXML private TextField newPriceField;
    @FXML private VBox createProductPane;

    @FXML private Label statusLabel;

    private final Session session;
    private final ProductService productService;
    private final CartService cartService;

    public StoreController(Session session, ProductService productService, CartService cartService) {
        this.session = session;
        this.productService = productService;
        this.cartService = cartService;
    }

    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        providerCol.setCellValueFactory(new PropertyValueFactory<>("providerUsername"));

        User user = session.getCurrentUser();
        if (user == null || !user.isProvider()) {
            createProductPane.setVisible(false);
            createProductPane.setManaged(false);
        }

        refreshProducts();
    }

    private void refreshProducts() {
        Async.run(productService::getAllProducts,
                products -> productsTable.setItems(FXCollections.observableArrayList(products)));
    }

    @FXML
    private void addSelectedToCart() {
        Product p = productsTable.getSelectionModel().getSelectedItem();
        if (p == null) {
            statusLabel.setText("Select a product first");
            return;
        }

        LocalDate date = datePicker.getValue();
        if (date == null) {
            statusLabel.setText("Select a date first");
            return;
        }

        cartService.addToCart(p.getId(), 1, date);
        statusLabel.setText("Added to cart: " + p.getName());
    }

    @FXML
    private void createProduct() {
        if (!session.isLoggedIn()) {
            statusLabel.setText("Login first");
            return;
        }

        String name = newNameField.getText();
        String desc = newDescField.getText();
        String priceText = newPriceField.getText();

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (Exception e) {
            statusLabel.setText("Invalid price");
            return;
        }

        String provider = session.getUsername();
        Async.run(() -> productService.addProduct(provider, name, desc, price), ok -> {
            if (!ok) {
                statusLabel.setText("Create failed (missing fields?)");
                return;
            }
            newNameField.clear();
            newDescField.clear();
            newPriceField.clear();
            refreshProducts();
            statusLabel.setText("Product created!");
        });
    }
}
