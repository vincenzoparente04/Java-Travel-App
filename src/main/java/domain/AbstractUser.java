package domain;

public class AbstractUser {
    private String username;
    private String password;
    private final UserRole role;

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }

    public AbstractUser(String username, String password, UserRole role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public boolean isCustomer() {
        return role == UserRole.CUSTOMER;
    }
    public boolean isProvider() {
        return role == UserRole.PROVIDER;
    }
}
