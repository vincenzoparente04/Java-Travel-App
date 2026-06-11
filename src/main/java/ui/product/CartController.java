package ui.product;

import domain.CartItem;
import domain.CartLine;
import domain.Product;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import sealytravel.Session;
import services.BookingService;
import services.CartService;
import services.ProductService;
import ui.util.Alerts;
import ui.util.Async;

import java.time.LocalDate;
import java.util.ArrayList;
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

    private final Session session;
    private final ProductService productService;
    private final CartService cartService;
    private final BookingService bookingService;

    public CartController(Session session, ProductService productService,
                          CartService cartService, BookingService bookingService) {
        this.session = session;
        this.productService = productService;
        this.cartService = cartService;
        this.bookingService = bookingService;
    }

    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        totalCol.setCellValueFactory(new PropertyValueFactory<>("total"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("bookingDate"));

        refresh();
    }

    private void refresh() {
        List<CartItem> cart = List.copyOf(cartService.getCart());

        Async.run(() -> {
            Map<Long, Product> productById = new HashMap<>();
            for (Product p : productService.getAllProducts()) {
                productById.put(p.getId(), p);
            }

            List<CartLine> lines = new ArrayList<>();
            for (CartItem item : cart) {
                Product p = productById.get(item.getProductId());
                String name = (p != null) ? p.getName() : ("Product #" + item.getProductId());
                double price = (p != null) ? p.getPrice() : 0.0;
                lines.add(new CartLine(item.getProductId(), name, price, item.getQuantity(), item.getBookingDate()));
            }
            return lines;
        }, lines -> cartTable.setItems(FXCollections.observableArrayList(lines)));
    }

    @FXML
    private void removeSelected() {
        CartLine line = cartTable.getSelectionModel().getSelectedItem();
        if (line == null) {
            statusLabel.setText("Select a line first");
            return;
        }
        if (!Alerts.confirm("Remove item", "Remove \"" + line.getName() + "\" from the cart?")) {
            return;
        }
        cartService.removeFromCart(line.getProductId());
        refresh();
        statusLabel.setText("Removed");
    }

    @FXML
    private void buy() {
        String username = session.getUsername();
        Async.run(() -> bookingService.checkout(username, cartService.getCart()), ok -> {
            if (ok) {
                statusLabel.setText("Booking created! Cart cleared.");
                refresh();
            } else {
                statusLabel.setText("Checkout failed (empty cart?)");
            }
        });
    }
}
