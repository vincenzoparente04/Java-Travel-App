package domain;

public class Product {
    private long id;
    private String providerUsername;
    private String name;
    private String description;
    private double price;

    public Product(long id, String providerUsername, String name, String description, double price) {
        this.id = id;
        this.providerUsername = providerUsername;
        this.name = name;
        this.description = description;
        this.price = price;
    }

    public long getId() { return id; }
    public String getProviderUsername() { return providerUsername; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
}
