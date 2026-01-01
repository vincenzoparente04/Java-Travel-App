package domain;

import java.time.LocalDate;

public class CartLine {
    private final long productId;
    private final String name;
    private final double price;
    private final int quantity;
    private final LocalDate bookingDate;

    public CartLine(long productId, String name, double price, int quantity, LocalDate bookingDate) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.bookingDate = bookingDate;
    }

    public long getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public double getTotal() { return price * quantity; }
    public LocalDate getBookingDate() { return bookingDate; }
}
