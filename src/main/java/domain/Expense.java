package domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Expense {
    private long id;
    private final String username;
    private final String title;
    private final ExpenseCategory category;
    private final BigDecimal amount;
    private final LocalDate date;

    public Expense(long id, String username, String title, ExpenseCategory category,
                   BigDecimal amount, LocalDate date) {
        this.id = id;
        this.username = username;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public long getId() { return id; }
    public String getUsername() { return username; }
    public String getTitle() { return title; }
    public ExpenseCategory getCategory() { return category; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getDate() { return date; }

    public void setId(long id) { this.id = id; }
}
