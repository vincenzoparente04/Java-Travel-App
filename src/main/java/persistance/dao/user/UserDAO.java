package persistance.dao.user;

import domain.User;

import java.util.List;

public interface UserDAO
{
    User getByUsername(String username);
    void add(User user);
    void updatePassword(String username, String passwordHash);
    void updateProfile(String username, String email, String country);
    List<String> searchUsernames(String query, int limit);
}
