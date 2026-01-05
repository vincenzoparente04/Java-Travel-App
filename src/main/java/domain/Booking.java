package domain;

import java.time.LocalDate;

public class Booking {
    private long id;
    private String userUsername;
    private long productId;
    private LocalDate date;

    public Booking(long id, String userUsername, long productId, LocalDate date) {
        this.id = id;
        this.userUsername = userUsername;
        this.productId = productId;
        this.date = date;
    }

    public long getId() { return id; }
    public String getUserUsername() { return userUsername; }
    public long getProductId() { return productId; }
    public LocalDate getDate() { return date; }
}
