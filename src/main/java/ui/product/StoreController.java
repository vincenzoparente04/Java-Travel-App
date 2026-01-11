package ui.product;

import domain.Product;
import facade.SessionFacade;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;
import javafx.scene.layout.VBox;
import domain.AbstractUser;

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

    private final SessionFacade session = SessionFacade.getInstance();

    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        providerCol.setCellValueFactory(new PropertyValueFactory<>("providerUsername"));


        AbstractUser user = session.getCurrentUser();
        if (user == null || !user.isProvider()) {
            // Hide provider-only UI
            createProductPane.setVisible(false);
            createProductPane.setManaged(false);
        }

        refreshProducts();


    }

    private void refreshProducts() {
        List<Product> products = session.getAllProducts();
        productsTable.setItems(FXCollections.observableArrayList(products));
    }

    @FXML
    private void addSelectedToCart() {
        Product p = productsTable.getSelectionModel().getSelectedItem();
        if (p == null) {
            statusLabel.setText("Select a product first");
            return;
        }

        // qui presumo tu abbia: session.addToCart(productId, qty)
        LocalDate date = datePicker.getValue();

        if (date==null) {
            statusLabel.setText("Select a date first");
        }

        session.addToCart(p.getId(), 1, date);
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

        boolean ok = session.addProduct(name, desc, price);
        if (!ok) {
            statusLabel.setText("Create failed (missing fields?)");
            return;
        }

        newNameField.clear();
        newDescField.clear();
        newPriceField.clear();

        refreshProducts();
        statusLabel.setText("Product created!");
    }
}
