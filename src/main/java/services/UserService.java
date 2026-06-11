package services;

import at.favre.lib.crypto.bcrypt.BCrypt;
import domain.User;
import domain.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import persistance.dao.user.UserDAO;

public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private static final int BCRYPT_COST = 12;

    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User login(String username, String password) {
        if (username == null || username.isBlank() ||
                password == null || password.isBlank()) {
            return null;
        }

        User user = userDAO.getByUsername(username);
        if (user == null) return null;

        String stored = user.getPassword();
        if (isBcryptHash(stored)) {
            BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), stored);
            if (!result.verified) return null;
        } else {
            // Legacy plaintext row: verify as-is, then upgrade to bcrypt on the spot.
            if (!password.equals(stored)) return null;
            userDAO.updatePassword(username, hash(password));
            log.info("Upgraded legacy plaintext password to bcrypt for user {}", username);
        }

        return user;
    }

    public boolean register(String username, String password, UserRole role, String email, String country) {
        if (username == null || username.isBlank() ||
                password == null || password.isBlank() || role == null) {
            return false;
        }
        User alreadyExisting = userDAO.getByUsername(username);
        if (alreadyExisting != null) {
            return false;
        }

        User newUser = new User(username, hash(password), role, email, country);
        userDAO.add(newUser);
        return true;
    }

    /**
     * @return null on success, otherwise a user-facing error message.
     */
    public String updateProfile(String username, String email, String country) {
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "Please enter a valid email address";
        }
        if (country == null || country.isBlank()) {
            return "Country cannot be empty";
        }
        userDAO.updateProfile(username, email.trim(), country.trim());
        return null;
    }

    /**
     * @return null on success, otherwise a user-facing error message.
     */
    public String changePassword(String username, String currentPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 4) {
            return "New password must be at least 4 characters";
        }
        User user = login(username, currentPassword);
        if (user == null) {
            return "Current password is incorrect";
        }
        userDAO.updatePassword(username, hash(newPassword));
        return null;
    }

    private static String hash(String password) {
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, password.toCharArray());
    }

    private static boolean isBcryptHash(String stored) {
        return stored != null && (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$"));
    }
}
