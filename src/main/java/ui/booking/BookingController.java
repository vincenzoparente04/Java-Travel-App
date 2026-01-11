package ui.booking;

import domain.Booking;
import domain.Product;
import facade.SessionFacade;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingController {

    public static class BookingRow {
        private final long id;
        private final String productName;
        private final LocalDate date;

        public BookingRow(long id, String productName, LocalDate date) {
            this.id = id;
            this.productName = productName;
            this.date = date;
        }

        public long getId() { return id; }
        public String getProductName() { return productName; }
        public LocalDate getDate() { return date; }
    }

    @FXML private TableView<BookingRow> bookingsTable;
    @FXML private TableColumn<BookingRow, Long> idCol;
    @FXML private TableColumn<BookingRow, String> productCol;
    @FXML private TableColumn<BookingRow, LocalDate> dateCol;

    @FXML private Label statusLabel;

    private final SessionFacade session = SessionFacade.getInstance();

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        productCol.setCellValueFactory(new PropertyValueFactory<>("productName"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        refreshTable();
    }

    @FXML
    private void refresh() {
        refreshTable();
    }

    private void refreshTable() {
        if (!session.isLoggedIn()) {
            statusLabel.setText("Login first");
            bookingsTable.setItems(FXCollections.observableArrayList());
            return;
        }

        Map<Long, Product> productById = new HashMap<>();
        for (Product p : session.getAllProducts()) {
            productById.put(p.getId(), p);
        }

        List<Booking> bookings = session.getMyBookings();
        var rows = new java.util.ArrayList<BookingRow>();

        for (Booking b : bookings) {
            Product p = productById.get(b.getProductId());
            String productName = (p != null) ? p.getName() : ("Product #" + b.getProductId());
            rows.add(new BookingRow(b.getId(), productName, b.getDate()));
        }

        bookingsTable.setItems(FXCollections.observableArrayList(rows));
        statusLabel.setText("Loaded " + rows.size() + " bookings");
    }
}
