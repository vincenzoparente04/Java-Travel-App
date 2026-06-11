package domain;

public class User {
    private final String username;
    private String password;
    private final UserRole role;
    private String email;
    private String country;

    public User(String username, String password, UserRole role, String email, String country) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
        this.country = country;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }
    public String getEmail() { return email; }
    public String getCountry() { return country; }

    public void setEmail(String email) { this.email = email; }
    public void setCountry(String country) { this.country = country; }

    public boolean isCustomer() {
        return role == UserRole.CUSTOMER;
    }

    public boolean isProvider() {
        return role == UserRole.PROVIDER;
    }
}
