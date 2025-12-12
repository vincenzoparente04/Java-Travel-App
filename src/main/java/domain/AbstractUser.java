package domain;

public class AbstractUser {
    private String username;
    private String password;

    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public AbstractUser(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
