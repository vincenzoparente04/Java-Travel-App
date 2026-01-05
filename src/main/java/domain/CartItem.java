package domain;

import java.time.LocalDate;

public class CartItem {
    private long productId;
    private int quantity;
    private LocalDate bookingDate;

    public CartItem(long productId, int quantity, LocalDate bookingDate) {
        if (bookingDate == null) {
            throw new IllegalArgumentException("Booking date is required");
        }
        if (quantity <= 0) {
            quantity = 1;
        }
        this.productId = productId;
        this.quantity = quantity;
        this.bookingDate = bookingDate;
    }

    public long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public LocalDate getBookingDate() { return bookingDate; }

    public void setQuantity(int quantity) {


        this.quantity = quantity;
    }
}
