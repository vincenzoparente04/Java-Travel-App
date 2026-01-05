package domain;

public class AbstractUser {
    private String username;
    private String password;
    private final UserRole role;
    private final String email;
    private final String country;

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }
    public String getEmail() { return email; }
    public String getCountry() { return country; }

    public AbstractUser(String username, String password, UserRole role, String email, String country) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
        this.country = country;
    }

    public boolean isCustomer() {
        return role == UserRole.CUSTOMER;
    }
    public boolean isProvider() {
        return role == UserRole.PROVIDER;
    }
}
