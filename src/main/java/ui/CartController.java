package ui;

import domain.CartItem;
import domain.CartLine;
import domain.Product;
import facade.SessionFacade;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartController {

    @FXML private TableView<CartLine> cartTable;
    @FXML private TableColumn<CartLine, String> nameCol;
    @FXML private TableColumn<CartLine, Integer> qtyCol;
    @FXML private TableColumn<CartLine, Double> totalCol;
    @FXML private TableColumn<CartLine, LocalDate> dateCol;

    @FXML private Label statusLabel;

    private final SessionFacade session = SessionFacade.getInstance();

    // cache prodotti (semplice)
    private Map<Long, Product> productById = new HashMap<>();

    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
        qtyCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("quantity"));
        totalCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("total"));
        dateCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("bookingDate"));
        // carico i prodotti una volta (serve getAllProducts in facade)

        List<Product> products = session.getAllProducts();
        for (Product p : products) {
            productById.put(p.getId(), p);
        }

        refresh();
    }

    private void refresh() {
        productById.clear();
        for (Product p : session.getAllProducts()) {
            productById.put(p.getId(), p);
        }

        List<CartItem> cart = session.getCart();
        var lines = new java.util.ArrayList<CartLine>();

        for (CartItem item : cart) {
            Product p = productById.get(item.getProductId());
            String name = (p != null) ? p.getName() : ("Product #" + item.getProductId());
            double price = (p != null) ? p.getPrice() : 0.0;

            lines.add(new CartLine(item.getProductId(), name, price, item.getQuantity(), item.getBookingDate()));
        }

        cartTable.setItems(FXCollections.observableArrayList(lines));
    }


    @FXML
    private void removeSelected() {
        CartLine line = cartTable.getSelectionModel().getSelectedItem();
        if (line == null) {
            statusLabel.setText("Select a line first");
            return;
        }
        session.removeFromCart(line.getProductId());
        refresh();
        statusLabel.setText("Removed");
    }

    @FXML
    private void buy() {


        boolean ok = session.checkout();
        if (ok) {
            statusLabel.setText("Booking created! Cart cleared.");
            refresh();
        } else {
            statusLabel.setText("Checkout failed (empty cart?)");
        }
    }
}
